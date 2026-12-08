import { useSyncExternalStore } from "react";

const listeners = new Set<() => void>();

let current = typeof window === "undefined" ? "/" : window.location.pathname;

function emit() {
  for (const listener of listeners) listener();
}

if (typeof window !== "undefined") {
  window.addEventListener("popstate", () => {
    current = window.location.pathname;
    emit();
  });
}

export function navigate(to: string): void {
  if (typeof window === "undefined" || to === current) return;
  window.history.pushState({}, "", to);
  current = window.location.pathname;
  emit();
  window.scrollTo({ top: 0 });
}

function subscribe(listener: () => void) {
  listeners.add(listener);
  return () => {
    listeners.delete(listener);
  };
}

function getSnapshot(): string {
  return current;
}

export function usePathname(): string {
  return useSyncExternalStore(subscribe, getSnapshot, getSnapshot);
}
