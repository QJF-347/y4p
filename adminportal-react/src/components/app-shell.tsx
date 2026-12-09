import type { ReactNode } from "react";
import { BarChart3, Building2, LogOut, Settings, Store } from "lucide-react";

import { Link } from "@/components/link";
import { Button } from "@/components/ui/button";
import { API_BASE, logout, useSession } from "@/lib/api";
import { usePathname } from "@/lib/router";
import { cn } from "@/lib/utils";

const navItems = [
  { label: "Businesses", to: "/", icon: Building2 },
  { label: "Metrics", to: "/metrics", icon: BarChart3 },
  { label: "Settings", to: "/settings", icon: Settings },
];

export function AppShell({ children }: { children: ReactNode }) {
  const session = useSession();
  const path = usePathname();

  return (
    <div className="min-h-screen bg-muted/30 md:flex">
      <aside className="hidden w-64 shrink-0 flex-col border-r bg-background md:flex">
        <div className="flex h-16 items-center gap-2 border-b px-6">
          <span className="flex size-8 items-center justify-center rounded-lg bg-primary text-primary-foreground">
            <Store className="size-4" />
          </span>
          <div className="leading-tight">
            <p className="text-sm font-semibold">Orange Admin</p>
            <p className="text-xs text-muted-foreground">Operations portal</p>
          </div>
        </div>

        <nav className="flex flex-col gap-1 p-3">
          {navItems.map(({ label, to, icon: Icon }) => {
            const active = to === "/" ? path === "/" || path.startsWith("/businesses") : path === to;
            return (
              <Link
                key={label}
                to={to}
                aria-current={active ? "page" : undefined}
                className={cn(
                  "flex items-center gap-2 rounded-md px-3 py-2 text-sm font-medium",
                  active ? "bg-secondary text-secondary-foreground" : "text-muted-foreground",
                )}
              >
                <Icon className="size-4" />
                {label}
              </Link>
            );
          })}
        </nav>

        <div className="mt-auto flex flex-col gap-1 border-t p-4 text-xs text-muted-foreground">
          <span className="truncate" title={session?.user.email}>
            {session?.user.email}
          </span>
          <span>
            {session?.user.role ?? "—"} · API <code>{API_BASE}</code>
          </span>
        </div>
      </aside>

      <div className="flex min-w-0 flex-1 flex-col">
        <header className="flex h-14 items-center gap-2 border-b bg-background px-4 md:h-16 md:px-8">
          <span className="flex size-7 items-center justify-center rounded-lg bg-primary text-primary-foreground md:hidden">
            <Store className="size-3.5" />
          </span>
          <span className="text-sm font-semibold md:hidden">Orange Admin</span>
          <span className="ml-auto flex items-center gap-3 text-sm text-muted-foreground">
            <span className="hidden sm:inline">
              {session?.user.name} · {session?.user.role}
            </span>
            <Button variant="outline" size="sm" onClick={() => void logout()}>
              <LogOut />
              Sign out
            </Button>
          </span>
        </header>

        <main className="flex-1 p-4 md:p-8">{children}</main>
      </div>
    </div>
  );
}
