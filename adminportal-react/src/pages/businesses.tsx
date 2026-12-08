import { useCallback, useEffect, useMemo, useState } from "react";
import {
  Building2,
  CalendarPlus,
  CircleDollarSign,
  ImageIcon,
  Mail,
  MapPin,
  Pencil,
  Plus,
  RefreshCw,
  Search,
  Trash2,
  TriangleAlert,
  Wallet,
} from "lucide-react";

import { Link } from "@/components/link";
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
import { Input } from "@/components/ui/input";
import {
  dashboardSummary,
  deleteBranch,
  errorMessage,
  listBranches,
  type Branch,
  type DashboardSummary,
} from "@/lib/api";
import { formatDate, formatKes, initials } from "@/lib/businesses";
import { navigate } from "@/lib/router";
import { cn } from "@/lib/utils";

export function BusinessesPage() {
  const [branches, setBranches] = useState<Branch[]>([]);
  const [summary, setSummary] = useState<DashboardSummary | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [query, setQuery] = useState("");
  const [deleting, setDeleting] = useState<Branch | null>(null);
  const [deleteError, setDeleteError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);

  const load = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const [list, stats] = await Promise.all([listBranches(), dashboardSummary()]);
      setBranches(list);
      setSummary(stats);
    } catch (err) {
      setError(errorMessage(err));
      setBranches([]);
      setSummary(null);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    void load();
  }, [load]);

  const filtered = useMemo(() => {
    const needle = query.trim().toLowerCase();
    if (!needle) return branches;
    return branches.filter(
      (branch) =>
        branch.name.toLowerCase().includes(needle) ||
        branch.code.toLowerCase().includes(needle) ||
        (branch.location ?? "").toLowerCase().includes(needle),
    );
  }, [branches, query]);

  async function confirmDelete() {
    if (!deleting) return;
    setBusy(true);
    setDeleteError(null);
    try {
      await deleteBranch(deleting.id);
      setDeleting(null);
      await load();
    } catch (err) {
      setDeleteError(errorMessage(err));
    } finally {
      setBusy(false);
    }
  }

  return (
    <div className="flex flex-col gap-6">
      <div className="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <h1 className="text-2xl font-semibold tracking-tight">Businesses</h1>
          <p className="text-sm text-muted-foreground">
            {loading
              ? "Loading branches…"
              : `${branches.length} business${branches.length === 1 ? "" : "es"} registered.`}
          </p>
        </div>
        <div className="flex items-center gap-2">
          <Button variant="outline" onClick={() => void load()} disabled={loading}>
            <RefreshCw className={cn(loading && "animate-spin")} />
            Refresh
          </Button>
          <Button onClick={() => navigate("/businesses/new")}>
            <Plus />
            New business
          </Button>
        </div>
      </div>

      <StatsGrid summary={summary} />

      {error ? (
        <Card className="flex-row items-start gap-3 border-destructive/30 bg-destructive/5 p-5">
          <TriangleAlert className="mt-0.5 size-4 shrink-0 text-destructive" />
          <div className="flex flex-col gap-2 text-sm">
            <p className="font-medium text-destructive">Could not load businesses</p>
            <p className="text-muted-foreground">{error}</p>
            <Button size="sm" variant="outline" className="w-fit" onClick={() => void load()}>
              Try again
            </Button>
          </div>
        </Card>
      ) : null}

      <div className="relative max-w-sm">
        <Search className="pointer-events-none absolute top-1/2 left-3 size-4 -translate-y-1/2 text-muted-foreground" />
        <Input
          value={query}
          onChange={(event) => setQuery(event.target.value)}
          placeholder="Search name, code or location…"
          className="pl-9"
          aria-label="Search businesses"
        />
      </div>

      {loading ? (
        <div className="grid gap-5 sm:grid-cols-2 xl:grid-cols-3">
          {[0, 1, 2].map((key) => (
            <div key={key} className="h-44 animate-pulse rounded-xl border bg-muted/40" />
          ))}
        </div>
      ) : filtered.length === 0 ? (
        <EmptyState
          hasBusinesses={branches.length > 0}
          onClearSearch={() => setQuery("")}
        />
      ) : (
        <div className="grid gap-5 sm:grid-cols-2 xl:grid-cols-3">
          {filtered.map((branch) => (
            <BusinessCard
              key={branch.id}
              branch={branch}
              onDelete={() => {
                setDeleteError(null);
                setDeleting(branch);
              }}
            />
          ))}
        </div>
      )}

      <Dialog
        open={Boolean(deleting)}
        onOpenChange={(open) => {
          if (!open && !busy) setDeleting(null);
        }}
      >
        <DialogContent>
          <DialogHeader>
            <DialogTitle>Delete business</DialogTitle>
            <DialogDescription>
              {deleting
                ? `"${deleting.name}" (${deleting.code}) will be soft-deleted. Devices and pending payments must be cleared first.`
                : ""}
            </DialogDescription>
          </DialogHeader>
          {deleteError ? (
            <p className="rounded-md border border-destructive/30 bg-destructive/10 px-3 py-2 text-sm text-destructive">
              {deleteError}
            </p>
          ) : null}
          <DialogFooter>
            <Button variant="outline" onClick={() => setDeleting(null)} disabled={busy}>
              Cancel
            </Button>
            <Button variant="destructive" onClick={() => void confirmDelete()} disabled={busy}>
              <Trash2 />
              Delete business
            </Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>
    </div>
  );
}

function StatsGrid({ summary }: { summary: DashboardSummary | null }) {
  const items = [
    {
      label: "Registered businesses",
      value: summary ? String(summary.branches_count) : "—",
      hint: summary ? `${summary.active_devices} live device${summary.active_devices === 1 ? "" : "s"}` : "Loading",
      icon: Building2,
    },
    {
      label: "Sales today",
      value: summary ? formatKes(summary.sales_today_cents) : "—",
      hint: summary
        ? `${summary.sales_today_count} paid sale${summary.sales_today_count === 1 ? "" : "s"}`
        : "Loading",
      icon: CircleDollarSign,
    },
    {
      label: "Pending payments",
      value: summary ? String(summary.pending_payments) : "—",
      hint: "Awaiting M-Pesa",
      icon: Wallet,
    },
    {
      label: "Low stock items",
      value: summary ? String(summary.low_stock_items) : "—",
      hint: "At or below 5 units",
      icon: TriangleAlert,
    },
  ];

  return (
    <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
      {items.map(({ label, value, hint, icon: Icon }) => (
        <Card key={label} className="gap-1.5 p-5">
          <div className="flex items-center justify-between gap-3">
            <p className="text-sm text-muted-foreground">{label}</p>
            <Icon className="size-4 shrink-0 text-muted-foreground" />
          </div>
          <p className="truncate text-2xl font-semibold tracking-tight" title={value}>
            {value}
          </p>
          <p className="truncate text-xs text-muted-foreground">{hint}</p>
        </Card>
      ))}
    </div>
  );
}

function BusinessLogo({ branch }: { branch: Branch }) {
  const logo = branch.logo_url ?? null;
  return (
    <div className="flex size-14 shrink-0 items-center justify-center overflow-hidden rounded-lg border bg-muted">
      {logo ? (
        <img src={logo} alt={`${branch.name} logo`} className="size-full object-contain p-1" />
      ) : initials(branch.name) ? (
        <span className="text-sm font-semibold text-muted-foreground">
          {initials(branch.name)}
        </span>
      ) : (
        <ImageIcon className="size-4 text-muted-foreground" />
      )}
    </div>
  );
}

function BusinessCard({ branch, onDelete }: { branch: Branch; onDelete: () => void }) {
  return (
    <div className="flex flex-col gap-4 rounded-xl border bg-card p-5 shadow-sm transition-shadow hover:shadow-md">
      <div className="flex items-start gap-3">
        <BusinessLogo branch={branch} />
        <div className="min-w-0 flex-1">
          <h2 className="truncate leading-tight font-semibold" title={branch.name}>
            {branch.name}
          </h2>
          <p className="mt-1 flex items-center gap-1.5 text-xs text-muted-foreground">
            <code className="truncate font-mono">{branch.code}</code>
          </p>
          {branch.location ? (
            <p className="mt-1 flex items-center gap-1.5 text-xs text-muted-foreground">
              <MapPin className="size-3 shrink-0" />
              <span className="truncate">{branch.location}</span>
            </p>
          ) : (
            <p className="mt-1 flex items-center gap-1.5 text-xs text-muted-foreground">
              <Mail className="size-3 shrink-0" />
              <span className="truncate">No location set</span>
            </p>
          )}
        </div>
        <span
          className={cn(
            "shrink-0 rounded-full border px-2.5 py-1 text-xs font-semibold",
            branch.is_active
              ? "border-emerald-500/30 bg-emerald-500/10 text-emerald-700 dark:text-emerald-400"
              : "bg-background text-muted-foreground",
          )}
        >
          {branch.is_active ? "Active" : "Paused"}
        </span>
      </div>

      <div className="mt-auto flex items-center justify-between gap-2 border-t pt-3">
        <span className="flex items-center gap-1.5 text-xs text-muted-foreground">
          <CalendarPlus className="size-3" />
          Added {formatDate(branch.created_at)}
        </span>
        <div className="flex items-center gap-1">
          <Button variant="ghost" size="sm" asChild>
            <Link to={`/businesses/${branch.id}/edit`}>
              <Pencil />
              Edit
            </Link>
          </Button>
          <Button variant="ghost" size="sm" onClick={onDelete}>
            <Trash2 />
            Delete
          </Button>
        </div>
      </div>
    </div>
  );
}

function EmptyState({
  hasBusinesses,
  onClearSearch,
}: {
  hasBusinesses: boolean;
  onClearSearch: () => void;
}) {
  return (
    <div className="flex flex-col items-center justify-center gap-3 rounded-xl border border-dashed p-12 text-center">
      <div className="flex size-11 items-center justify-center rounded-full bg-muted">
        <Building2 className="size-5 text-muted-foreground" />
      </div>
      <div>
        <p className="font-medium">{hasBusinesses ? "No matching businesses" : "No businesses yet"}</p>
        <p className="text-sm text-muted-foreground">
          {hasBusinesses
            ? "Try a different name, code or location."
            : "Register your first business with its owner login."}
        </p>
      </div>
      {hasBusinesses ? (
        <Button variant="outline" size="sm" onClick={onClearSearch}>
          Clear search
        </Button>
      ) : (
        <Button size="sm" onClick={() => navigate("/businesses/new")}>
          <Plus />
          New business
        </Button>
      )}
    </div>
  );
}
