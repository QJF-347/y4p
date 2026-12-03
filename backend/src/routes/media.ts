import { createReadStream } from "node:fs";
import { mkdir, stat, writeFile } from "node:fs/promises";
import { join } from "node:path";
import type { FastifyInstance } from "fastify";
import type { Deps, Guards } from "../app.js";
import { ApiError, badRequest, notFound } from "../lib/errors.js";
import { newId } from "../lib/ids.js";

/** Product images: stored on disk under MEDIA_DIR, served from /api/v1/media/<file>. */
const EXTENSION_BY_TYPE: Record<string, string> = {
  "image/jpeg": "jpg",
  "image/png": "png",
  "image/webp": "webp",
  "image/gif": "gif",
};

const TYPE_BY_EXTENSION: Record<string, string> = {
  jpg: "image/jpeg",
  png: "image/png",
  webp: "image/webp",
  gif: "image/gif",
};

export const MEDIA_MAX_BYTES = 2 * 1024 * 1024;

// Generated names only: keeps traversal in the URL from ever reaching the filesystem.
const FILE_NAME = /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}\.(?:jpg|png|webp|gif)$/;

function mediaDir(deps: Deps): string {
  return deps.config.MEDIA_DIR;
}

export function registerMediaRoutes(app: FastifyInstance, deps: Deps, guards: Guards): void {
  /**
   * Uploads one product image and returns the value to store in product.image_url.
   * The URL is a path relative to the server root, so clients resolve it against
   * the backend URL they are already configured with.
   */
  app.post(
    "/media",
    { preHandler: async (req) => void (await guards.requireAdmin(req)) },
    async (req, reply) => {
      const file = await req.file({ limits: { fileSize: MEDIA_MAX_BYTES, files: 1 } });
      if (!file) {
        throw badRequest("MEDIA_MISSING_FILE", 'Attach the image as multipart field "file"');
      }

      const extension = EXTENSION_BY_TYPE[file.mimetype];
      if (!extension) {
        throw badRequest("MEDIA_UNSUPPORTED_TYPE", "Only JPEG, PNG, WebP or GIF images are accepted", {
          content_type: file.mimetype,
        });
      }

      let bytes: Buffer;
      try {
        bytes = await file.toBuffer();
      } catch (err) {
        if ((err as { code?: string }).code === "FST_REQ_FILE_TOO_LARGE") {
          throw new ApiError(413, "MEDIA_TOO_LARGE", `Images must be ${MEDIA_MAX_BYTES} bytes or smaller`);
        }
        throw err;
      }

      const name = `${newId()}.${extension}`;
      await mkdir(mediaDir(deps), { recursive: true });
      await writeFile(join(mediaDir(deps), name), bytes);

      reply.status(201).send({
        id: name.slice(0, -extension.length - 1),
        url: `/api/v1/media/${name}`,
        content_type: file.mimetype,
        size: bytes.byteLength,
      });
    },
  );

  /** Public: POS and admin image views cannot send an Authorization header. */
  app.get("/media/:file", async (req, reply) => {
    const { file } = req.params as { file: string };
    if (!FILE_NAME.test(file)) throw notFound("MEDIA_NOT_FOUND", "Image does not exist");

    const path = join(mediaDir(deps), file);
    let isFile = false;
    try {
      isFile = (await stat(path)).isFile();
    } catch {
      isFile = false;
    }
    if (!isFile) throw notFound("MEDIA_NOT_FOUND", "Image does not exist");

    const extension = file.slice(file.lastIndexOf(".") + 1);
    reply
      .type(TYPE_BY_EXTENSION[extension] ?? "application/octet-stream")
      .header("cache-control", "public, max-age=31536000, immutable");
    return reply.send(createReadStream(path));
  });
}
