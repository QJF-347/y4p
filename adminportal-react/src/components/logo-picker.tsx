import { useRef, type ChangeEvent } from "react";
import { ImagePlus, Trash2, UploadCloud } from "lucide-react";

import { Button } from "@/components/ui/button";
import { Label } from "@/components/ui/label";
import { cn } from "@/lib/utils";

export const MAX_LOGO_BYTES = 2 * 1024 * 1024;
const ACCEPTED_TYPES = ["image/jpeg", "image/png", "image/webp", "image/gif"];

export function LogoPicker({
  preview,
  onPick,
  onClear,
  onError,
  error,
  disabled = false,
}: {
  preview: string | null;
  onPick: (file: File) => void;
  onClear: () => void;
  onError: (message: string) => void;
  error?: string;
  disabled?: boolean;
}) {
  const inputRef = useRef<HTMLInputElement>(null);

  function handleFile(event: ChangeEvent<HTMLInputElement>) {
    const file = event.target.files?.[0];
    event.target.value = "";
    if (!file) return;
    if (!ACCEPTED_TYPES.includes(file.type)) {
      onError("Use a JPEG, PNG, WebP or GIF image.");
      return;
    }
    if (file.size > MAX_LOGO_BYTES) {
      onError("Logo must be 2 MB or smaller.");
      return;
    }
    onPick(file);
  }

  return (
    <div className="flex flex-col gap-2">
      <Label htmlFor="business-logo">Logo</Label>
      <div
        className={cn(
          "relative flex aspect-square w-full max-w-40 items-center justify-center overflow-hidden rounded-lg border border-dashed bg-muted/40",
          error && "border-destructive",
        )}
      >
        {preview ? (
          <>
            <img src={preview} alt="Business logo preview" className="size-full object-contain p-2" />
            <div className="absolute inset-x-0 bottom-0 flex justify-end gap-1.5 bg-gradient-to-t from-black/60 to-transparent p-2">
              <Button
                type="button"
                size="icon"
                variant="secondary"
                aria-label="Replace logo"
                title="Replace logo"
                disabled={disabled}
                onClick={() => inputRef.current?.click()}
              >
                <UploadCloud />
              </Button>
              <Button
                type="button"
                size="icon"
                variant="destructive"
                aria-label="Remove logo"
                title="Remove logo"
                disabled={disabled}
                onClick={onClear}
              >
                <Trash2 />
              </Button>
            </div>
          </>
        ) : (
          <button
            type="button"
            disabled={disabled}
            onClick={() => inputRef.current?.click()}
            className="flex size-full flex-col items-center justify-center gap-2 px-2 text-center text-muted-foreground transition-colors hover:text-foreground disabled:opacity-50"
          >
            <ImagePlus className="size-7" />
            <span className="text-sm font-medium">Upload a logo</span>
            <span className="text-xs">JPEG, PNG, WebP or GIF · 2 MB</span>
          </button>
        )}
        <input
          ref={inputRef}
          id="business-logo"
          type="file"
          accept={ACCEPTED_TYPES.join(",")}
          className="sr-only"
          onChange={handleFile}
        />
      </div>
      {error ? <p className="text-sm text-destructive">{error}</p> : null}
    </div>
  );
}
