import { useCallback, useEffect, useMemo, useState } from "react";
import {
  Activity,
  Building2,
  ChartColumn,
  GitBranch,
  Loader2,
  RefreshCw,
  TrendingUp,
  TriangleAlert,
} from "lucide-react";

import { Button } from "@/components/ui/button";
import { Card } from "@/components/ui/card";
import { errorMessage, listBusinesses, type Business } from "@/lib/api";
import { navigate } from "@/lib/router";
import { cn } from "@/lib/utils";

type MonthBucket = { label: string; key: string; count: number };

export function MetricsPage() {
  const [businesses, setBusinesses] = useState<Business[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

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

  const metrics = useMemo(() => computeMetrics(businesses), [businesses]);

  return (
    <div className="flex flex-col gap-6">
      <div className="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <h1 className="text-2xl font-semibold tracking-tight">Metrics</h1>
          <p className="text-sm text-muted-foreground">
            How the platform is growing and how branches spread across businesses.
          </p>
        </div>
        <Button variant="outline" onClick={() => void load()} disabled={loading}>
          <RefreshCw className={cn(loading && "animate-spin")} />
          Refresh
        </Button>
      </div>

      {error ? (
        <Card className="flex-row items-start gap-3 border-destructive/30 bg-destructive/5 p-5">
          <TriangleAlert className="mt-0.5 size-4 shrink-0 text-destructive" />
          <div className="flex flex-col gap-2 text-sm">
            <p className="font-medium text-destructive">Could not load metrics</p>
            <p className="text-muted-foreground">{error}</p>
            <Button size="sm" variant="outline" className="w-fit" onClick={() => void load()}>
              Try again
            </Button>
          </div>
        </Card>
      ) : null}

      {loading ? (
        <div className="flex items-center gap-2 rounded-xl border bg-card p-10 text-sm text-muted-foreground">
          <Loader2 className="size-4 animate-spin" />
          Crunching numbers…
        </div>
      ) : businesses.length === 0 && !error ? (
        <Card className="items-center gap-3 border-dashed p-12 text-center">
          <div className="flex size-11 items-center justify-center rounded-full bg-muted">
            <ChartColumn className="size-5 text-muted-foreground" />
          </div>
          <div>
            <p className="font-medium">No data to visualise yet</p>
            <p className="text-sm text-muted-foreground">
              Register a business and its numbers will show up here.
            </p>
          </div>
          <Button size="sm" onClick={() => navigate("/businesses/new")}>
            <Building2 />
            New business
          </Button>
        </Card>
      ) : (
        <>
          <KpiRow metrics={metrics} />

          <div className="grid gap-5 lg:grid-cols-3">
            <Card className="gap-4 p-6 lg:col-span-2">
              <div className="flex items-start justify-between gap-3">
                <div>
                  <h2 className="text-sm font-semibold">Branches per business</h2>
                  <p className="text-xs text-muted-foreground">
                    {metrics.hasBranchData
                      ? `Across ${metrics.businessCount} registered business${metrics.businessCount === 1 ? "" : "es"}.`
                      : "The API does not report branch counts yet."}
                  </p>
                </div>
                <span className="flex size-8 shrink-0 items-center justify-center rounded-lg bg-muted">
                  <GitBranch className="size-4 text-muted-foreground" />
                </span>
              </div>

              {metrics.branchBars.length > 0 ? (
                <div className="flex flex-col gap-3">
                  {metrics.branchBars.map((bar) => (
                    <div key={bar.id} className="flex items-center gap-3">
                      <span
                        className="w-36 shrink-0 truncate text-sm"
                        title={bar.name}
                      >
                        {bar.name}
                      </span>
                      <div className="h-2.5 min-w-0 flex-1 overflow-hidden rounded-full bg-muted">
                        <div
                          className="h-full rounded-full bg-gradient-to-r from-primary to-primary/50 transition-[width] duration-500"
                          style={{ width: `${Math.max(bar.share, 3)}%` }}
                        />
                      </div>
                      <span className="w-16 shrink-0 text-right text-xs tabular-nums text-muted-foreground">
                        {bar.count} branch{bar.count === 1 ? "" : "es"}
                      </span>
                    </div>
                  ))}
                  {metrics.hiddenBars > 0 ? (
                    <p className="text-xs text-muted-foreground">
                      +{metrics.hiddenBars} more business{metrics.hiddenBars === 1 ? "" : "es"} not shown
                    </p>
                  ) : null}
                </div>
              ) : (
                <p className="rounded-lg border border-dashed p-6 text-center text-sm text-muted-foreground">
                  No branch counts reported by the API.
                </p>
              )}
            </Card>

            <Card className="gap-4 p-6">
              <div>
                <h2 className="text-sm font-semibold">Branch coverage</h2>
                <p className="text-xs text-muted-foreground">
                  Businesses with at least one branch.
                </p>
              </div>

              {metrics.hasBranchData ? (
                <div className="flex flex-col items-center gap-5">
                  <DonutChart
                    percent={metrics.coveragePercent}
                    label={`${metrics.coveragePercent}%`}
                    caption="covered"
                  />
                  <div className="flex w-full flex-col gap-2 text-sm">
                    <LegendRow
                      color="bg-emerald-500"
                      label="With branches"
                      value={metrics.withBranches}
                    />
                    <LegendRow
                      color="bg-muted-foreground/30"
                      label="No branches"
                      value={metrics.withoutBranches}
                    />
                  </div>
                </div>
              ) : (
                <p className="rounded-lg border border-dashed p-6 text-center text-sm text-muted-foreground">
                  Waiting for branch counts.
                </p>
              )}
            </Card>
          </div>

          <Card className="gap-5 p-6">
            <div className="flex items-start justify-between gap-3">
              <div>
                <h2 className="text-sm font-semibold">Businesses registered</h2>
                <p className="text-xs text-muted-foreground">Last six months.</p>
              </div>
              <span className="flex size-8 shrink-0 items-center justify-center rounded-lg bg-muted">
                <TrendingUp className="size-4 text-muted-foreground" />
              </span>
            </div>
            <MonthlyChart months={metrics.months} />
          </Card>

          <p className="text-xs text-muted-foreground">
            Computed from <code>GET /businesses</code>; no separate metrics endpoint is used.
          </p>
        </>
      )}
    </div>
  );
}

function computeMetrics(businesses: Business[]) {
  const businessCount = businesses.length;
  const hasBranchData = businesses.some(
    (business) => typeof business.branches_count === "number",
  );
  const branchCount = businesses.reduce(
    (total, business) => total + (business.branches_count ?? 0),
    0,
  );

  const withBranches = businesses.filter(
    (business) => (business.branches_count ?? 0) > 0,
  ).length;
  const withoutBranches = businessCount - withBranches;

  const maxBranches = Math.max(
    1,
    ...businesses.map((business) => business.branches_count ?? 0),
  );
  const ranked = [...businesses].sort(
    (a, b) => (b.branches_count ?? 0) - (a.branches_count ?? 0),
  );
  const branchBars = ranked.slice(0, 8).map((business) => ({
    id: business.id,
    name: business.name,
    count: business.branches_count ?? 0,
    share: ((business.branches_count ?? 0) / maxBranches) * 100,
  }));

  const months = lastMonths(6);
  for (const business of businesses) {
    const date = new Date(business.created_at);
    if (Number.isNaN(date.getTime())) continue;
    const key = monthKey(date);
    const bucket = months.find((month) => month.key === key);
    if (bucket) bucket.count += 1;
  }

  const now = new Date();
  const thisMonthKey = monthKey(now);
  const newThisMonth =
    months.find((month) => month.key === thisMonthKey)?.count ?? 0;

  return {
    businessCount,
    hasBranchData,
    branchCount,
    withBranches,
    withoutBranches,
    coveragePercent:
      businessCount > 0 ? Math.round((withBranches / businessCount) * 100) : 0,
    averageBranches: businessCount > 0 ? branchCount / businessCount : 0,
    branchBars,
    hiddenBars: Math.max(0, businessCount - branchBars.length),
    months,
    newThisMonth,
    largest: ranked[0] ?? null,
  };
}

function monthKey(date: Date): string {
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, "0")}`;
}

function lastMonths(count: number): MonthBucket[] {
  const months: MonthBucket[] = [];
  const cursor = new Date();
  cursor.setDate(1);
  for (let index = count - 1; index >= 0; index -= 1) {
    const date = new Date(cursor.getFullYear(), cursor.getMonth() - index, 1);
    months.push({
      key: monthKey(date),
      label: date.toLocaleDateString(undefined, { month: "short" }),
      count: 0,
    });
  }
  return months;
}

function KpiRow({ metrics }: { metrics: ReturnType<typeof computeMetrics> }) {
  const items = [
    {
      label: "Registered businesses",
      value: String(metrics.businessCount),
      hint: `${metrics.newThisMonth} added this month`,
      icon: Building2,
    },
    {
      label: "Branches",
      value: metrics.hasBranchData ? String(metrics.branchCount) : "—",
      hint: metrics.hasBranchData ? "Across all businesses" : "Not reported by API",
      icon: GitBranch,
    },
    {
      label: "Avg branches",
      value: metrics.hasBranchData ? metrics.averageBranches.toFixed(1) : "—",
      hint: "Per business",
      icon: Activity,
    },
    {
      label: "Largest business",
      value: metrics.largest?.name ?? "—",
      hint: metrics.hasBranchData
        ? `${metrics.largest?.branches_count ?? 0} branches`
        : "No branch data",
      icon: TrendingUp,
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
          <p className="truncate text-xs text-muted-foreground" title={hint}>
            {hint}
          </p>
        </Card>
      ))}
    </div>
  );
}

const RADIUS = 15.9155;

function DonutChart({
  percent,
  label,
  caption,
}: {
  percent: number;
  label: string;
  caption: string;
}) {
  const covered = Math.min(100, Math.max(0, percent));
  return (
    <div className="relative flex size-40 items-center justify-center">
      <svg viewBox="0 0 42 42" className="size-full -rotate-90">
        <circle
          cx="21"
          cy="21"
          r={RADIUS}
          fill="none"
          stroke="currentColor"
          strokeWidth="5"
          className="text-muted"
        />
        <circle
          cx="21"
          cy="21"
          r={RADIUS}
          fill="none"
          stroke="currentColor"
          strokeWidth="5"
          strokeLinecap="round"
          className="text-emerald-500 transition-[stroke-dasharray] duration-500"
          strokeDasharray={`${covered} ${100 - covered}`}
        />
      </svg>
      <div className="absolute flex flex-col items-center">
        <span className="text-2xl font-semibold tracking-tight">{label}</span>
        <span className="text-xs text-muted-foreground">{caption}</span>
      </div>
    </div>
  );
}

function LegendRow({
  color,
  label,
  value,
}: {
  color: string;
  label: string;
  value: number;
}) {
  return (
    <div className="flex items-center justify-between gap-2">
      <span className="flex items-center gap-2 text-muted-foreground">
        <span className={cn("size-2.5 rounded-full", color)} />
        {label}
      </span>
      <span className="font-medium tabular-nums">{value}</span>
    </div>
  );
}

function MonthlyChart({ months }: { months: MonthBucket[] }) {
  const max = Math.max(1, ...months.map((month) => month.count));
  return (
    <div className="flex h-48 items-end gap-3 sm:gap-5">
      {months.map((month) => (
        <div key={month.key} className="flex h-full min-w-0 flex-1 flex-col items-center gap-2">
          <div className="flex w-full flex-1 items-end">
            <div className="group relative flex w-full items-end justify-center">
              <span className="absolute -top-6 text-xs font-medium tabular-nums text-muted-foreground opacity-0 transition-opacity group-hover:opacity-100">
                {month.count}
              </span>
              <div
                className={cn(
                  "w-full rounded-t-md bg-gradient-to-t from-primary/70 to-primary transition-[height] duration-500",
                  month.count === 0 && "bg-muted from-muted to-muted",
                )}
                style={{ height: `${(month.count / max) * 100}%`, minHeight: month.count > 0 ? "0.5rem" : "2px" }}
                title={`${month.label}: ${month.count} business${month.count === 1 ? "" : "es"}`}
              />
            </div>
          </div>
          <span className="text-xs text-muted-foreground">{month.label}</span>
        </div>
      ))}
    </div>
  );
}
