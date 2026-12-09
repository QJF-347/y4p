import { useEffect, useState, type FormEvent } from "react";
import { ArrowLeft, Loader2, Save } from "lucide-react";

import { Link } from "@/components/link";
import { LogoPicker } from "@/components/logo-picker";
import { Button } from "@/components/ui/button";
import { Card } from "@/components/ui/card";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Textarea } from "@/components/ui/textarea";
import { errorMessage, getBusiness, updateBusiness, uploadLogo } from "@/lib/api";
import { formatDate } from "@/lib/businesses";
import { navigate } from "@/lib/router";

export function EditBusinessPage({ id }: { id: string }) {
  const [name, setName] = useState("");
  const [description, setDescription] = useState("");
  const [email, setEmail] = useState<string | null>(null);
  const [createdAt, setCreatedAt] = useState<string | null>(null);
  const [logoUrl, setLogoUrl] = useState<string | null>(null);
  const [logoChanged, setLogoChanged] = useState(false);
  const [picked, setPicked] = useState<{ file: File; preview: string } | null>(null);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [status, setStatus] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [nameError, setNameError] = useState<string | null>(null);
  const [logoError, setLogoError] = useState<string | null>(null);

  useEffect(() => {
    let cancelled = false;
    setLoading(true);
    getBusiness(id)
      .then((business) => {
        if (cancelled) return;
        setName(business.name);
        setDescription(business.description ?? "");
        setEmail(business.email);
        setCreatedAt(business.created_at);
        setLogoUrl(business.logo_url ?? null);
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
      let nextLogoUrl = logoUrl;
      if (picked) {
        setStatus("Uploading logo…");
        nextLogoUrl = await uploadLogo(picked.file);
      }
      setStatus("Saving changes…");
      await updateBusiness(id, {
        name: name.trim(),
        description: description.trim().length > 0 ? description.trim() : null,
        ...(logoChanged ? { logo_url: nextLogoUrl } : {}),
      });
      navigate("/");
    } catch (err) {
      setError(errorMessage(err));
    } finally {
      setSaving(false);
      setStatus(null);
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
            {email ? (
              <>
                {email} · created {formatDate(createdAt)}
              </>
            ) : (
              "Loading business…"
            )}
          </p>
        </div>
      </div>

      {loading ? (
        <Card className="flex-row items-center gap-2 p-6 text-sm text-muted-foreground">
          <Loader2 className="size-4 animate-spin" />
          Loading business…
        </Card>
      ) : (
        <form onSubmit={handleSubmit} className="flex flex-col gap-5" noValidate>
          <Card className="gap-5 p-6">
            <div className="grid gap-5 sm:grid-cols-[10rem_1fr]">
              <LogoPicker
                preview={picked?.preview ?? logoUrl}
                error={logoError ?? undefined}
                disabled={saving}
                onPick={(file) => {
                  setPicked({ file, preview: URL.createObjectURL(file) });
                  setLogoChanged(true);
                  setLogoError(null);
                }}
                onClear={() => {
                  if (picked) URL.revokeObjectURL(picked.preview);
                  setPicked(null);
                  setLogoUrl(null);
                  setLogoChanged(true);
                }}
                onError={setLogoError}
              />

              <div className="flex flex-col gap-5">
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
                  <Label htmlFor="edit-description">Description</Label>
                  <Textarea
                    id="edit-description"
                    rows={3}
                    value={description}
                    onChange={(event) => setDescription(event.target.value)}
                    disabled={saving}
                  />
                </div>
              </div>
            </div>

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
            {status ? <span className="mr-auto text-sm text-muted-foreground">{status}</span> : null}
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
