import { useState, type FormEvent } from "react";
import { ArrowLeft, Building2, Loader2, Plus } from "lucide-react";

import { Link } from "@/components/link";
import { LogoPicker } from "@/components/logo-picker";
import { Button } from "@/components/ui/button";
import { Card } from "@/components/ui/card";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Textarea } from "@/components/ui/textarea";
import { createBusiness, errorMessage, uploadLogo } from "@/lib/api";
import {
  BRANCH_CODE_PATTERN,
  MIN_PASSWORD_LENGTH,
  normalizeBranchCode,
} from "@/lib/businesses";
import { navigate } from "@/lib/router";

type FormState = {
  name: string;
  code: string;
  location: string;
  ownerName: string;
  ownerEmail: string;
  password: string;
};

type FormErrors = Partial<Record<keyof FormState | "logo", string>>;

const emptyForm: FormState = {
  name: "",
  code: "",
  location: "",
  ownerName: "",
  ownerEmail: "",
  password: "",
};

const EMAIL_PATTERN = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

export function NewBusinessPage() {
  const [form, setForm] = useState<FormState>(emptyForm);
  const [logo, setLogo] = useState<{ file: File; preview: string } | null>(null);
  const [errors, setErrors] = useState<FormErrors>({});
  const [formError, setFormError] = useState<string | null>(null);
  const [status, setStatus] = useState<string | null>(null);
  const [saving, setSaving] = useState(false);

  function update<K extends keyof FormState>(key: K, value: FormState[K]) {
    setForm((current) => ({ ...current, [key]: value }));
    setErrors((current) => ({ ...current, [key]: undefined }));
  }

  function validate(): FormErrors {
    const next: FormErrors = {};
    if (!form.name.trim()) next.name = "Business name is required.";
    if (!form.code.trim()) next.code = "A branch code is required.";
    else if (!BRANCH_CODE_PATTERN.test(form.code)) {
      next.code = "2–12 characters, A–Z, 0–9 or hyphen.";
    }
    if (!form.ownerName.trim()) next.ownerName = "Owner name is required.";
    if (!form.ownerEmail.trim()) next.ownerEmail = "Login email is required.";
    else if (!EMAIL_PATTERN.test(form.ownerEmail.trim())) {
      next.ownerEmail = "Enter a valid email address.";
    }
    if (!form.password) next.password = "A password is required.";
    else if (form.password.length < MIN_PASSWORD_LENGTH) {
      next.password = `Use at least ${MIN_PASSWORD_LENGTH} characters.`;
    }
    return next;
  }

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setFormError(null);

    const nextErrors = validate();
    if (Object.keys(nextErrors).length > 0) {
      setErrors(nextErrors);
      return;
    }

    setSaving(true);
    try {
      let logoUrl: string | null = null;
      if (logo) {
        setStatus("Uploading logo…");
        logoUrl = await uploadLogo(logo.file);
      }
      setStatus("Creating business and owner account…");
      await createBusiness({
        name: form.name.trim(),
        code: form.code.trim(),
        location: form.location.trim(),
        logoUrl,
        ownerName: form.ownerName.trim(),
        ownerEmail: form.ownerEmail.trim().toLowerCase(),
        password: form.password,
      });
      navigate("/");
    } catch (err) {
      setFormError(errorMessage(err));
    } finally {
      setSaving(false);
      setStatus(null);
    }
  }

  return (
    <div className="mx-auto flex w-full max-w-3xl flex-col gap-6">
      <div className="flex flex-col gap-3">
        <Link
          to="/"
          className="inline-flex w-fit items-center gap-1.5 text-sm text-muted-foreground hover:text-foreground"
        >
          <ArrowLeft className="size-4" />
          Back to businesses
        </Link>
        <div>
          <h1 className="text-2xl font-semibold tracking-tight">New business</h1>
          <p className="text-sm text-muted-foreground">
            Creates a branch and the OWNER account that signs in to its POS.
          </p>
        </div>
      </div>

      <form onSubmit={handleSubmit} className="flex flex-col gap-5" noValidate>
        <Card className="gap-5 p-6">
          <div className="flex items-center gap-2">
            <Building2 className="size-4 text-muted-foreground" />
            <h2 className="text-sm font-semibold">Business details</h2>
          </div>

          <div className="grid gap-5 sm:grid-cols-[10rem_1fr]">
            <LogoPicker
              preview={logo?.preview ?? null}
              error={errors.logo}
              disabled={saving}
              onPick={(file) => {
                setLogo({ file, preview: URL.createObjectURL(file) });
                setErrors((current) => ({ ...current, logo: undefined }));
              }}
              onClear={() => {
                if (logo) URL.revokeObjectURL(logo.preview);
                setLogo(null);
              }}
              onError={(message) => setErrors((current) => ({ ...current, logo: message }))}
            />

            <div className="flex flex-col gap-5">
              <div className="flex flex-col gap-2">
                <Label htmlFor="business-name">Business name</Label>
                <Input
                  id="business-name"
                  placeholder="Kilimani Coffee House"
                  value={form.name}
                  onChange={(event) => update("name", event.target.value)}
                  aria-invalid={Boolean(errors.name)}
                  disabled={saving}
                />
                {errors.name ? <p className="text-sm text-destructive">{errors.name}</p> : null}
              </div>

              <div className="flex flex-col gap-2">
                <Label htmlFor="business-code">Branch code</Label>
                <Input
                  id="business-code"
                  placeholder="NBO-CBD-01"
                  value={form.code}
                  onChange={(event) => update("code", normalizeBranchCode(event.target.value))}
                  aria-invalid={Boolean(errors.code)}
                  disabled={saving}
                  className="font-mono uppercase"
                />
                {errors.code ? (
                  <p className="text-sm text-destructive">{errors.code}</p>
                ) : (
                  <p className="text-xs text-muted-foreground">
                    Immutable once created; used in receipt numbers.
                  </p>
                )}
              </div>
            </div>
          </div>

          <div className="flex flex-col gap-2">
            <Label htmlFor="business-location">Location or description</Label>
            <Textarea
              id="business-location"
              placeholder="Ground floor, Kilimani Square, Nairobi"
              rows={3}
              value={form.location}
              onChange={(event) => update("location", event.target.value)}
              disabled={saving}
            />
          </div>

          {logo ? (
            <p className="text-xs text-muted-foreground">
              The logo is uploaded through <code>/media</code> and sent as{" "}
              <code>logo_url</code>; it is shown once the API stores that field on branches.
            </p>
          ) : null}
        </Card>

        <Card className="gap-5 p-6">
          <div className="flex flex-col gap-1">
            <h2 className="text-sm font-semibold">Owner login</h2>
            <p className="text-xs text-muted-foreground">
              The API hashes the password with Argon2id; it is never stored in the browser.
            </p>
          </div>

          <div className="grid gap-5 sm:grid-cols-2">
            <div className="flex flex-col gap-2">
              <Label htmlFor="owner-name">Owner name</Label>
              <Input
                id="owner-name"
                placeholder="Wanjiku Mwangi"
                value={form.ownerName}
                onChange={(event) => update("ownerName", event.target.value)}
                aria-invalid={Boolean(errors.ownerName)}
                disabled={saving}
              />
              {errors.ownerName ? (
                <p className="text-sm text-destructive">{errors.ownerName}</p>
              ) : null}
            </div>

            <div className="flex flex-col gap-2">
              <Label htmlFor="owner-email">Login email</Label>
              <Input
                id="owner-email"
                type="email"
                autoComplete="off"
                placeholder="owner@example.co.ke"
                value={form.ownerEmail}
                onChange={(event) => update("ownerEmail", event.target.value)}
                aria-invalid={Boolean(errors.ownerEmail)}
                disabled={saving}
              />
              {errors.ownerEmail ? (
                <p className="text-sm text-destructive">{errors.ownerEmail}</p>
              ) : null}
            </div>
          </div>

          <div className="flex flex-col gap-2 sm:max-w-xs">
            <Label htmlFor="owner-password">Password</Label>
            <Input
              id="owner-password"
              type="password"
              autoComplete="new-password"
              placeholder={`At least ${MIN_PASSWORD_LENGTH} characters`}
              value={form.password}
              onChange={(event) => update("password", event.target.value)}
              aria-invalid={Boolean(errors.password)}
              disabled={saving}
            />
            {errors.password ? (
              <p className="text-sm text-destructive">{errors.password}</p>
            ) : null}
          </div>
        </Card>

        {formError ? (
          <p className="rounded-md border border-destructive/30 bg-destructive/10 px-3 py-2 text-sm text-destructive">
            {formError}
          </p>
        ) : null}

        <div className="flex items-center justify-end gap-2">
          {status ? <span className="mr-auto text-sm text-muted-foreground">{status}</span> : null}
          <Button type="button" variant="outline" onClick={() => navigate("/")} disabled={saving}>
            Cancel
          </Button>
          <Button type="submit" disabled={saving}>
            {saving ? <Loader2 className="animate-spin" /> : <Plus />}
            Create business
          </Button>
        </div>
      </form>
    </div>
  );
}
