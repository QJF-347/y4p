import { useEffect, useState, type FormEvent } from "react";
import { ArrowLeft, Loader2, Save } from "lucide-react";

import { Link } from "@/components/link";
import { Button } from "@/components/ui/button";
import { Card } from "@/components/ui/card";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Textarea } from "@/components/ui/textarea";
import { errorMessage, getBranch, updateBranch } from "@/lib/api";
import { formatDate } from "@/lib/businesses";
import { navigate } from "@/lib/router";

export function EditBusinessPage({ id }: { id: string }) {
  const [name, setName] = useState("");
  const [location, setLocation] = useState("");
  const [isActive, setIsActive] = useState(true);
  const [code, setCode] = useState<string | null>(null);
  const [createdAt, setCreatedAt] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [nameError, setNameError] = useState<string | null>(null);

  useEffect(() => {
    let cancelled = false;
    setLoading(true);
    getBranch(id)
      .then((branch) => {
        if (cancelled) return;
        setName(branch.name);
        setLocation(branch.location ?? "");
        setIsActive(branch.is_active);
        setCode(branch.code);
        setCreatedAt(branch.created_at);
        setError(null);
      })
      .catch((err: unknown) => {
        if (!cancelled) setError(errorMessage(err));
      })
      .finally(() => {
        if (!cancelled) setLoading(false);
      });
    return () => {
      cancelled = true;
    };
  }, [id]);

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setError(null);
    if (!name.trim()) {
      setNameError("Business name is required.");
      return;
    }
    setNameError(null);
    setSaving(true);
    try {
      await updateBranch(id, {
        name: name.trim(),
        location: location.trim().length > 0 ? location.trim() : null,
        is_active: isActive,
      });
      navigate("/");
    } catch (err) {
      setError(errorMessage(err));
    } finally {
      setSaving(false);
    }
  }

  return (
    <div className="mx-auto flex w-full max-w-2xl flex-col gap-6">
      <div className="flex flex-col gap-3">
        <Link
          to="/"
          className="inline-flex w-fit items-center gap-1.5 text-sm text-muted-foreground hover:text-foreground"
        >
          <ArrowLeft className="size-4" />
          Back to businesses
        </Link>
        <div>
          <h1 className="text-2xl font-semibold tracking-tight">Edit business</h1>
          <p className="text-sm text-muted-foreground">
            {code ? (
              <>
                Branch code <code className="font-mono">{code}</code> · created{" "}
                {formatDate(createdAt)}
              </>
            ) : (
              "Loading branch…"
            )}
          </p>
        </div>
      </div>

      {loading ? (
        <Card className="flex-row items-center gap-2 p-6 text-sm text-muted-foreground">
          <Loader2 className="size-4 animate-spin" />
          Loading branch…
        </Card>
      ) : (
        <form onSubmit={handleSubmit} className="flex flex-col gap-5" noValidate>
          <Card className="gap-5 p-6">
            <div className="flex flex-col gap-2">
              <Label htmlFor="edit-name">Business name</Label>
              <Input
                id="edit-name"
                value={name}
                onChange={(event) => setName(event.target.value)}
                aria-invalid={Boolean(nameError)}
                disabled={saving}
              />
              {nameError ? <p className="text-sm text-destructive">{nameError}</p> : null}
            </div>

            <div className="flex flex-col gap-2">
              <Label htmlFor="edit-location">Location or description</Label>
              <Textarea
                id="edit-location"
                rows={3}
                value={location}
                onChange={(event) => setLocation(event.target.value)}
                disabled={saving}
              />
            </div>

            <label className="flex items-center gap-2 text-sm">
              <input
                type="checkbox"
                className="size-4 rounded border-input"
                checked={isActive}
                onChange={(event) => setIsActive(event.target.checked)}
                disabled={saving}
              />
              Branch is active
            </label>

            <p className="text-xs text-muted-foreground">
              The owner login cannot be changed here — the API has no user-update endpoint yet.
            </p>
          </Card>

          {error ? (
            <p className="rounded-md border border-destructive/30 bg-destructive/10 px-3 py-2 text-sm text-destructive">
              {error}
            </p>
          ) : null}

          <div className="flex items-center justify-end gap-2">
            <Button type="button" variant="outline" onClick={() => navigate("/")} disabled={saving}>
              Cancel
            </Button>
            <Button type="submit" disabled={saving}>
              {saving ? <Loader2 className="animate-spin" /> : <Save />}
              Save changes
            </Button>
          </div>
        </form>
      )}
    </div>
  );
}
