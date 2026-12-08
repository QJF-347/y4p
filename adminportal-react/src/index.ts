import { serve } from "bun";
import index from "./index.html";

/**
 * The admin API lives on its own origin (backend/, default :8080). Proxying
 * `/api/*` through this server keeps the browser same-origin, so the portal
 * needs no CORS setup on the backend. Point BACKEND_URL at it to change hosts.
 */
const BACKEND_URL = (process.env.BACKEND_URL ?? "http://localhost:8080").replace(/\/+$/, "");

const server = serve({
  routes: {
    "/api/*": async (req) => {
      const url = new URL(req.url);
      const headers = new Headers(req.headers);
      headers.delete("host");
      headers.delete("connection");

      try {
        return await fetch(`${BACKEND_URL}${url.pathname}${url.search}`, {
          method: req.method,
          headers,
          body: req.method === "GET" || req.method === "HEAD" ? undefined : req.body,
          redirect: "manual",
        });
      } catch {
        return Response.json(
          {
            error: {
              code: "BACKEND_UNREACHABLE",
              message: `Cannot reach the API at ${BACKEND_URL}`,
            },
          },
          { status: 502 },
        );
      }
    },
    /* SPA fallback: every other path renders the React app. */
    "/*": index,
  },

  development: process.env.NODE_ENV !== "production" && {
    hmr: true,
    console: true,
  },
});

console.log(`🚀 Server running at ${server.url}`);
console.log(`   API proxy /api/* → ${BACKEND_URL}`);
