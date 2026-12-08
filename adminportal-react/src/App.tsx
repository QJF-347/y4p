import { useEffect, useState } from "react";
import { Loader2 } from "lucide-react";

import { AppShell } from "./components/app-shell";
import { restoreSession, useSession } from "./lib/api";
import { navigate, usePathname } from "./lib/router";
import { BusinessesPage } from "./pages/businesses";
import { EditBusinessPage } from "./pages/business-edit";
import { NewBusinessPage } from "./pages/business-new";
import { LoginPage } from "./pages/login";

const EDIT_PATTERN = /^\/businesses\/([^/]+)\/edit$/;

export function App() {
  const session = useSession();
  const path = usePathname();
  const [checking, setChecking] = useState(true);

  // Re-validate a stored token before showing anything.
  useEffect(() => {
    void restoreSession().finally(() => setChecking(false));
  }, []);

  // Keep the address bar and the session in step.
  useEffect(() => {
    if (checking) return;
    if (!session && path !== "/login") navigate("/login");
    else if (session && path === "/login") navigate("/");
  }, [checking, session, path]);

  if (checking) {
    return (
      <div className="flex min-h-screen items-center justify-center text-sm text-muted-foreground">
        <Loader2 className="mr-2 size-4 animate-spin" />
        Checking session…
      </div>
    );
  }

  if (!session) return <LoginPage />;

  return (
    <AppShell>
      <Screen path={path} />
    </AppShell>
  );
}

function Screen({ path }: { path: string }) {
  if (path === "/" || path === "") return <BusinessesPage />;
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
