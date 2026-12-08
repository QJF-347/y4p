/** Branch code rule — DATA_CONTRACT.md §2.1 (`^[A-Z0-9-]{2,12}$`). */
export const BRANCH_CODE_PATTERN = /^[A-Z0-9-]{2,12}$/;

export const MIN_PASSWORD_LENGTH = 8;

const KES = new Intl.NumberFormat(undefined, {
  style: "currency",
  currency: "KES",
  maximumFractionDigits: 0,
});

/** Money is integer cents on the wire (DATA_CONTRACT.md §1). */
export function formatKes(cents: number): string {
  if (!Number.isFinite(cents)) return "—";
  return KES.format(cents / 100);
}

export function formatDate(iso: string | null): string {
  if (!iso) return "—";
  const date = new Date(iso);
  if (Number.isNaN(date.getTime())) return "—";
  return date.toLocaleDateString(undefined, {
    day: "numeric",
    month: "short",
    year: "numeric",
  });
}

export function initials(name: string): string {
  return name
    .split(/\s+/)
    .filter(Boolean)
    .slice(0, 2)
    .map((word) => word[0]?.toUpperCase() ?? "")
    .join("");
}

/** Uppercases and drops anything the branch-code rule does not allow. */
export function normalizeBranchCode(value: string): string {
  return value
    .toUpperCase()
    .replace(/[^A-Z0-9-]/g, "")
    .slice(0, 12);
}
