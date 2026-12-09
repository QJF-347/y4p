import { useState } from "react";
import {
  CircleCheck,
  Database,
  Loader2,
  LogOut,
  Monitor,
  Moon,
  Palette,
  Plug,
  Sun,
  TriangleAlert,
  Trash2,
  X,
} from "lucide-react";

import { Button } from "@/components/ui/button";
import { Card } from "@/components/ui/card";
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/components/ui/dialog";
import { API_BASE, errorMessage, listBusinesses, logout, useSession } from "@/lib/api";
import { resetPreferences, setTheme, useTheme, type Theme } from "@/lib/preferences";
import { cn } from "@/lib/utils";

type ConnectionState =
  | { status: "idle" }
  | { status: "checking" }
  | { status: "ok"; message: string }
  | { status: "error"; message: string };

const THEMES: { value: Theme; label: string; hint: string; icon: typeof Sun }[] = [
  { value: "light", label: "Light", hint: "Bright surfaces", icon: Sun },
  { value: "dark", label: "Dark", hint: "Dimmed for night work", icon: Moon },
  { value: "system", label: "System", hint: "Follow the OS preference", icon: Monitor },
];

export function SettingsPage() {
  const session = useSession();
  const theme = useTheme();
  const [connection, setConnection] = useState<ConnectionState>({ status: "idle" });
  const [confirmClear, setConfirmClear] = useState(false);
  const [cleared, setCleared] = useState(false);

  async function testConnection() {
    setConnection({ status: "checking" });
    try {
      const businesses = await listBusinesses();
      setConnection({
        status: "ok",
        message: `API reachable — ${businesses.length} business${businesses.length === 1 ? "" : "es"} returned.`,
      });
    } catch (err) {
      setConnection({ status: "error", message: errorMessage(err) });
    }
  }

  async function clearLocalData() {
    await logout();
    resetPreferences();
    setConfirmClear(false);
    setCleared(true);
    setConnection({ status: "idle" });
  }

  return (
    <div className="mx-auto flex w-full max-w-4xl flex-col gap-6">
      <div>
        <h1 className="text-2xl font-semibold tracking-tight">Settings</h1>
        <p className="text-sm text-muted-foreground">
          Portal preferences and the environment this browser is connected to.
        </p>
      </div>

      <Card className="gap-5 p-6">
        <SectionHeading icon={Palette} title="Appearance" hint="Stored in this browser." />
        <div className="grid gap-3 sm:grid-cols-3">
          {THEMES.map(({ value, label, hint, icon: Icon }) => {
            const selected = theme === value;
            return (
              <button
                key={value}
                type="button"
                onClick={() => setTheme(value)}
                aria-pressed={selected}
                className={cn(
                  "flex items-start gap-3 rounded-lg border p-4 text-left transition-colors",
                  selected
                    ? "border-primary bg-accent text-accent-foreground"
                    : "hover:bg-muted/60",
                )}
              >
                <span
                  className={cn(
                    "flex size-8 shrink-0 items-center justify-center rounded-md",
                    selected ? "bg-primary text-primary-foreground" : "bg-muted",
                  )}
                >
                  <Icon className="size-4" />
                </span>
                <span className="min-w-0">
                  <span className="flex items-center gap-1.5 text-sm font-medium">
                    {label}
                    {selected ? <CircleCheck className="size-3.5" /> : null}
                  </span>
                  <span className="block text-xs text-muted-foreground">{hint}</span>
                </span>
              </button>
            );
          })}
        </div>
      </Card>

      <Card className="gap-5 p-6">
        <SectionHeading
          icon={Plug}
          title="API connection"
          hint="The portal proxies /api/* through its own Bun server."
        />
        <div className="flex flex-col gap-3 rounded-lg border bg-muted/30 p-4 text-sm">
          <div className="flex flex-wrap items-center justify-between gap-2">
            <span className="text-muted-foreground">Base URL</span>
            <code className="font-mono text-xs">{API_BASE}</code>
          </div>
          <div className="flex flex-wrap items-center justify-between gap-2">
            <span className="text-muted-foreground">Auth gate</span>
            <span className="text-xs">
              Session checking is paused (see <code>src/App.tsx</code>).
            </span>
          </div>
        </div>
        <div className="flex flex-wrap items-center gap-3">
          <Button
            variant="outline"
            onClick={() => void testConnection()}
            disabled={connection.status === "checking"}
          >
            {connection.status === "checking" ? (
              <Loader2 className="animate-spin" />
            ) : (
              <Plug />
            )}
            Test connection
          </Button>
          {connection.status === "ok" ? (
            <p className="flex items-center gap-1.5 text-sm text-emerald-600 dark:text-emerald-400">
              <CircleCheck className="size-4" />
              {connection.message}
            </p>
          ) : null}
          {connection.status === "error" ? (
            <p className="flex items-center gap-1.5 text-sm text-destructive">
              <TriangleAlert className="size-4" />
              {connection.message}
            </p>
          ) : null}
        </div>
      </Card>

      <Card className="gap-5 p-6">
        <SectionHeading icon={Database} title="Account" hint="Who is signed in to this portal." />
        {session ? (
          <div className="flex flex-wrap items-center justify-between gap-3 rounded-lg border bg-muted/30 p-4">
            <div className="text-sm">
              <p className="font-medium">{session.user.name}</p>
              <p className="text-muted-foreground">
                {session.user.email} · {session.user.role}
              </p>
            </div>
            <Button variant="outline" onClick={() => void logout()}>
              <LogOut />
              Sign out
            </Button>
          </div>
        ) : (
          <p className="rounded-lg border border-dashed p-4 text-sm text-muted-foreground">
            Not signed in. Authentication is temporarily disabled while the portal features are
            being built, so no session is required.
          </p>
        )}
      </Card>

      <Card className="gap-5 border-destructive/30 p-6">
        <SectionHeading
          icon={Trash2}
          title="Local data"
          hint="Clears the stored session and appearance preference in this browser."
        />
        <div className="flex flex-wrap items-center gap-3">
          <Button variant="destructive" onClick={() => setConfirmClear(true)}>
            <Trash2 />
            Clear local data
          </Button>
          {cleared ? (
            <p className="flex items-center gap-1.5 text-sm text-muted-foreground">
              <CircleCheck className="size-4" />
              Local data cleared.
            </p>
          ) : null}
        </div>
      </Card>

      <Dialog open={confirmClear} onOpenChange={setConfirmClear}>
        <DialogContent>
          <DialogHeader>
            <DialogTitle>Clear local data</DialogTitle>
            <DialogDescription>
              This signs you out and resets the theme preference to “System”. Nothing on the
              server is changed.
            </DialogDescription>
          </DialogHeader>
          <DialogFooter>
            <Button variant="outline" onClick={() => setConfirmClear(false)}>
              <X />
              Cancel
            </Button>
            <Button variant="destructive" onClick={() => void clearLocalData()}>
              <Trash2 />
              Clear
            </Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>
    </div>
  );
}

function SectionHeading({
  icon: Icon,
  title,
  hint,
}: {
  icon: typeof Sun;
  title: string;
  hint: string;
}) {
  return (
    <div className="flex items-start gap-3">
      <span className="flex size-8 shrink-0 items-center justify-center rounded-lg bg-muted">
        <Icon className="size-4 text-muted-foreground" />
      </span>
      <div>
        <h2 className="text-sm font-semibold">{title}</h2>
        <p className="text-xs text-muted-foreground">{hint}</p>
      </div>
    </div>
  );
}
