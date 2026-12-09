import { useSyncExternalStore } from "react";

export type Theme = "light" | "dark" | "system";

const THEME_KEY = "orange.admin.theme";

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

function readStoredTheme(): Theme {
  try {
    const raw = localStorage.getItem(THEME_KEY);
    if (raw === "light" || raw === "dark" || raw === "system") return raw;
  } catch {
    // Storage can be unavailable (private mode); fall back to the system theme.
  }
  return "system";
}

const media =
  typeof window !== "undefined" && typeof window.matchMedia === "function"
    ? window.matchMedia("(prefers-color-scheme: dark)")
    : null;

function prefersDark(): boolean {
  return media?.matches ?? false;
}

let theme: Theme = readStoredTheme();

function applyTheme() {
  if (typeof document === "undefined") return;
  const dark = theme === "dark" || (theme === "system" && prefersDark());
  document.documentElement.classList.toggle("dark", dark);
}

applyTheme();
media?.addEventListener("change", () => {
  if (theme === "system") applyTheme();
});

function getTheme(): Theme {
  return theme;
}

export function useTheme(): Theme {
  return useSyncExternalStore(subscribe, getTheme, getTheme);
}

export function setTheme(next: Theme) {
  theme = next;
  try {
    localStorage.setItem(THEME_KEY, next);
  } catch {
    // In-memory preference still applies for this session.
  }
  applyTheme();
  emit();
}

/** Restores the default (follow the operating system) and forgets the stored choice. */
export function resetPreferences() {
  try {
    localStorage.removeItem(THEME_KEY);
  } catch {
    // Nothing stored to remove.
  }
  theme = "system";
  applyTheme();
  emit();
}
