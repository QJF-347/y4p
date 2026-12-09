import { useEffect, useState } from "react";
import { Loader2 } from "lucide-react";

import { AppShell } from "./components/app-shell";
import { restoreSession, useSession } from "./lib/api";
import { navigate, usePathname } from "./lib/router";
import { BusinessesPage } from "./pages/businesses";
import { EditBusinessPage } from "./pages/business-edit";
import { NewBusinessPage } from "./pages/business-new";
import { LoginPage } from "./pages/login";
import { MetricsPage } from "./pages/metrics";
import { SettingsPage } from "./pages/settings";

const EDIT_PATTERN = /^\/businesses\/([^/]+)\/edit$/;

/**
 * Session checking is paused while the admin features are being built out.
 * Set this back to `true` to restore the login gate and startup validation.
 */
const AUTH_ENABLED = false;

export function App() {
  const session = useSession();
  const path = usePathname();
  const [checking, setChecking] = useState(AUTH_ENABLED);

  // Re-validate a stored token before showing anything.
  useEffect(() => {
    if (!AUTH_ENABLED) return;
    void restoreSession().finally(() => setChecking(false));
  }, []);

  // Keep the address bar and the session in step.
  useEffect(() => {
    if (!AUTH_ENABLED || checking) return;
    if (!session && path !== "/login") navigate("/login");
    else if (session && path === "/login") navigate("/");
  }, [checking, session, path]);

  if (AUTH_ENABLED && checking) {
    return (
      <div className="flex min-h-screen items-center justify-center text-sm text-muted-foreground">
        <Loader2 className="mr-2 size-4 animate-spin" />
        Checking session…
      </div>
    );
  }

  if (AUTH_ENABLED && !session) return <LoginPage />;

  return (
    <AppShell>
      <Screen path={path} />
    </AppShell>
  );
}

function Screen({ path }: { path: string }) {
  if (path === "/" || path === "") return <BusinessesPage />;
  if (path === "/metrics") return <MetricsPage />;
  if (path === "/settings") return <SettingsPage />;
  if (path === "/businesses/new") return <NewBusinessPage />;

  const edit = EDIT_PATTERN.exec(path);
  if (edit?.[1]) return <EditBusinessPage id={edit[1]} />;

  return (
    <div className="flex flex-col items-start gap-2">
      <h1 className="text-2xl font-semibold tracking-tight">Page not found</h1>
      <p className="text-sm text-muted-foreground">
        Nothing lives at <code>{path}</code>.
      </p>
    </div>
  );
}

export default App;
