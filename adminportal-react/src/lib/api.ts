import { useSyncExternalStore } from "react";

export type Role = "OWNER" | "MANAGER";

export type SessionUser = {
  id: string;
  name: string;
  email: string;
  role: Role;
  branch_ids: string[];
};

export type Session = {
  access_token: string;
  refresh_token: string;
  user: SessionUser;
};

/**
 * Business wire shape. A business owns zero or more branches and the owner
 * account that signs in to them; `branches_count` is read when present.
 */
export type Business = {
  id: string;
  name: string;
  description: string | null;
  logo_url: string | null;
  /** Login email of the business owner. */
  email: string;
  branches_count?: number;
  created_at: string;
  updated_at: string;
  deleted_at: string | null;
};

export type NewBusinessInput = {
  name: string;
  description: string;
  logoUrl: string | null;
  email: string;
  password: string;
};

export type BusinessPatch = {
  name?: string;
  description?: string | null;
  logo_url?: string | null;
};

export class ApiError extends Error {
  readonly status: number;
  readonly code: string;

  constructor(status: number, code: string, message: string) {
    super(message);
    this.name = "ApiError";
    this.status = status;
    this.code = code;
  }
}

const STORAGE_KEY = "orange.admin.session";

/**
 * Same-origin by default: the Bun server proxies `/api/*` to the backend
 * (`BACKEND_URL`, see src/index.ts), which keeps the browser out of CORS.
 * Set BUN_PUBLIC_API_BASE to call the API host directly instead.
 */
function resolveApiBase(): string {
  const configured = typeof process !== "undefined" ? process.env.BUN_PUBLIC_API_BASE ?? "" : "";
  const trimmed = configured.trim().replace(/\/+$/, "");
  return trimmed.length > 0 ? trimmed : "/api/v1";
}

export const API_BASE = resolveApiBase();

function readStoredSession(): Session | null {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (!raw) return null;
    const parsed = JSON.parse(raw) as Partial<Session>;
    if (!parsed.access_token || !parsed.refresh_token || !parsed.user) return null;
    return {
      access_token: parsed.access_token,
      refresh_token: parsed.refresh_token,
      user: parsed.user,
    };
  } catch {
    return null;
  }
}

let session: Session | null = readStoredSession();

const listeners = new Set<() => void>();

function emit() {
  for (const listener of listeners) listener();
}

function subscribe(listener: () => void) {
  listeners.add(listener);
  return () => {
    listeners.delete(listener);
  };
}

function getSnapshot(): Session | null {
  return session;
}

export function useSession(): Session | null {
  return useSyncExternalStore(subscribe, getSnapshot, getSnapshot);
}

function setSession(next: Session | null) {
  session = next;
  try {
    if (next) localStorage.setItem(STORAGE_KEY, JSON.stringify(next));
    else localStorage.removeItem(STORAGE_KEY);
  } catch {
    // Storage can be unavailable (private mode); the in-memory session still works.
  }
  emit();
}

async function readBody(response: Response): Promise<unknown> {
  if (response.status === 204) return null;
  const text = await response.text();
  if (!text) return null;
  try {
    return JSON.parse(text) as unknown;
  } catch {
    return text;
  }
}

function toError(status: number, body: unknown): ApiError {
  const envelope = body as { error?: { code?: string; message?: string } } | null;
  const code = envelope?.error?.code ?? "REQUEST_FAILED";
  const message =
    envelope?.error?.message ??
    (typeof body === "string" && body.trim().length > 0
      ? body.trim()
      : `Request failed with status ${status}`);
  return new ApiError(status, code, message);
}

async function send(path: string, init: RequestInit = {}): Promise<Response> {
  const headers = new Headers(init.headers);
  headers.set("accept", "application/json");
  if (session) headers.set("authorization", `Bearer ${session.access_token}`);
  try {
    return await fetch(`${API_BASE}${path}`, { ...init, headers });
  } catch {
    throw new ApiError(
      0,
      "NETWORK_ERROR",
      `Cannot reach the API at ${API_BASE}. Is the backend running?`,
    );
  }
}

async function refreshSession(): Promise<boolean> {
  const current = session;
  if (!current) return false;
  try {
    const response = await fetch(`${API_BASE}/auth/refresh`, {
      method: "POST",
      headers: { "content-type": "application/json", accept: "application/json" },
      body: JSON.stringify({ refresh_token: current.refresh_token }),
    });
    if (!response.ok) return false;
    const next = (await response.json()) as {
      access_token: string;
      refresh_token: string;
      user?: SessionUser;
    };
    setSession({
      access_token: next.access_token,
      refresh_token: next.refresh_token,
      user: next.user ?? current.user,
    });
    return true;
  } catch {
    return false;
  }
}

/**
 * Authenticated call: attaches the bearer token and transparently retries once
 * after a 401 by rotating the refresh token (API_CONTRACT.md §1.1).
 */
async function call<T>(path: string, init: RequestInit = {}): Promise<T> {
  let response = await send(path, init);
  if (response.status === 401 && session) {
    if (await refreshSession()) response = await send(path, init);
    else setSession(null);
  }
  const body = await readBody(response);
  if (!response.ok) throw toError(response.status, body);
  return body as T;
}

export async function login(email: string, password: string): Promise<void> {
  const response = await send("/auth/login", {
    method: "POST",
    headers: { "content-type": "application/json" },
    body: JSON.stringify({ email, password }),
  });
  const body = await readBody(response);
  if (!response.ok) throw toError(response.status, body);
  setSession(body as Session);
}

/** Re-validates a stored token on startup; drops it only on a 401. */
export async function restoreSession(): Promise<void> {
  if (!session) return;
  try {
    const body = await call<{ user: SessionUser }>("/auth/me");
    const current = session;
    if (current) setSession({ ...current, user: body.user });
  } catch (error) {
    if (error instanceof ApiError && error.status === 401) setSession(null);
  }
}

export async function logout(): Promise<void> {
  const current = session;
  setSession(null);
  if (!current) return;
  try {
    await fetch(`${API_BASE}/auth/logout`, {
      method: "POST",
      headers: {
        authorization: `Bearer ${current.access_token}`,
        "content-type": "application/json",
      },
      body: JSON.stringify({ refresh_token: current.refresh_token }),
    });
  } catch {
    // Best effort: the local session is already gone.
  }
}

export async function listBusinesses(): Promise<Business[]> {
  const body = await call<{ data: Business[] }>("/businesses");
  return body.data;
}

export async function getBusiness(id: string): Promise<Business> {
  return call<Business>(`/businesses/${encodeURIComponent(id)}`);
}

export async function updateBusiness(id: string, patch: BusinessPatch): Promise<Business> {
  return call<Business>(`/businesses/${encodeURIComponent(id)}`, {
    method: "PATCH",
    headers: { "content-type": "application/json" },
    body: JSON.stringify(patch),
  });
}

/** Deletes the business together with every branch that belongs to it. */
export async function deleteBusiness(id: string): Promise<void> {
  await call<null>(`/businesses/${encodeURIComponent(id)}`, { method: "DELETE" });
}

/** Uploads a logo through the media endpoint and returns its server path. */
export async function uploadLogo(file: File): Promise<string> {
  const form = new FormData();
  form.append("file", file);
  const body = await call<{ url: string }>("/media", { method: "POST", body: form });
  return body.url;
}

/**
 * Registers a business and its owner login in one call. The API creates the
 * OWNER account for `email`; no branches are created from the portal.
 */
export async function createBusiness(input: NewBusinessInput): Promise<Business> {
  const payload: Record<string, unknown> = {
    name: input.name,
    description: input.description,
    email: input.email,
    password: input.password,
  };
  if (input.logoUrl) payload.logo_url = input.logoUrl;

  return call<Business>("/businesses", {
    method: "POST",
    headers: { "content-type": "application/json" },
    body: JSON.stringify(payload),
  });
}

export function errorMessage(error: unknown): string {
  if (error instanceof ApiError) return error.message;
  if (error instanceof Error) return error.message;
  return "Something went wrong.";
}
