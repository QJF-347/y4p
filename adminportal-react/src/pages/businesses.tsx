import { useCallback, useEffect, useMemo, useState } from "react";
import {
  Building2,
  CalendarPlus,
  GitBranch,
  ImageIcon,
  Mail,
  Pencil,
  Plus,
  RefreshCw,
  Search,
  Trash2,
  TriangleAlert,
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
import { deleteBusiness, errorMessage, listBusinesses, type Business } from "@/lib/api";
import { formatDate, initials } from "@/lib/businesses";
import { navigate } from "@/lib/router";
import { cn } from "@/lib/utils";

export function BusinessesPage() {
  const [businesses, setBusinesses] = useState<Business[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [query, setQuery] = useState("");
  const [deleting, setDeleting] = useState<Business | null>(null);
  const [deleteError, setDeleteError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);

  const load = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      setBusinesses(await listBusinesses());
    } catch (err) {
      setError(errorMessage(err));
      setBusinesses([]);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    void load();
  }, [load]);

  const filtered = useMemo(() => {
    const needle = query.trim().toLowerCase();
    if (!needle) return businesses;
    return businesses.filter(
      (business) =>
        business.name.toLowerCase().includes(needle) ||
        business.email.toLowerCase().includes(needle) ||
        (business.description ?? "").toLowerCase().includes(needle),
    );
  }, [businesses, query]);

  async function confirmDelete() {
    if (!deleting) return;
    setBusy(true);
    setDeleteError(null);
    try {
      await deleteBusiness(deleting.id);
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
              ? "Loading businesses…"
              : `${businesses.length} business${businesses.length === 1 ? "" : "es"} registered.`}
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
          placeholder="Search name, email or description…"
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
          hasBusinesses={businesses.length > 0}
          onClearSearch={() => setQuery("")}
        />
      ) : (
        <div className="grid gap-5 sm:grid-cols-2 xl:grid-cols-3">
          {filtered.map((business) => (
            <BusinessCard
              key={business.id}
              business={business}
              onDelete={() => {
                setDeleteError(null);
                setDeleting(business);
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
                ? `"${deleting.name}" and every branch that belongs to it will be deleted. The owner will no longer be able to sign in to orangemain or orangeadmin.`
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

function BusinessLogo({ business }: { business: Business }) {
  const logo = business.logo_url ?? null;
  return (
    <div className="flex size-14 shrink-0 items-center justify-center overflow-hidden rounded-lg border bg-muted">
      {logo ? (
        <img src={logo} alt={`${business.name} logo`} className="size-full object-contain p-1" />
      ) : initials(business.name) ? (
        <span className="text-sm font-semibold text-muted-foreground">
          {initials(business.name)}
        </span>
      ) : (
        <ImageIcon className="size-4 text-muted-foreground" />
      )}
    </div>
  );
}

function BusinessCard({ business, onDelete }: { business: Business; onDelete: () => void }) {
  return (
    <div className="flex flex-col gap-4 rounded-xl border bg-card p-5 shadow-sm transition-shadow hover:shadow-md">
      <div className="flex items-start gap-3">
        <BusinessLogo business={business} />
        <div className="min-w-0 flex-1">
          <h2 className="truncate leading-tight font-semibold" title={business.name}>
            {business.name}
          </h2>
          <p className="mt-1 flex items-center gap-1.5 text-xs text-muted-foreground">
            <Mail className="size-3 shrink-0" />
            <span className="truncate" title={business.email}>
              {business.email}
            </span>
          </p>
        </div>
      </div>

      <p className="line-clamp-2 min-h-10 text-sm text-muted-foreground">
        {business.description?.trim() ? business.description : "No description set."}
      </p>

      <div className="mt-auto flex items-center justify-between gap-2 border-t pt-3">
        <span className="flex flex-wrap items-center gap-x-3 gap-y-1 text-xs text-muted-foreground">
          <span className="flex items-center gap-1.5">
            <CalendarPlus className="size-3" />
            Added {formatDate(business.created_at)}
          </span>
          {typeof business.branches_count === "number" ? (
            <span className="flex items-center gap-1.5">
              <GitBranch className="size-3" />
              {business.branches_count} branch{business.branches_count === 1 ? "" : "es"}
            </span>
          ) : null}
        </span>
        <div className="flex items-center gap-1">
          <Button variant="ghost" size="sm" asChild>
            <Link to={`/businesses/${business.id}/edit`}>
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
            ? "Try a different name, email or description."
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
