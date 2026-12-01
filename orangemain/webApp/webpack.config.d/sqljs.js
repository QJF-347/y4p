// sql.js (used by the SQLDelight web worker) has Node-only code paths that
// webpack 5 tries to resolve because `fs`/`path`/`crypto` are required at the
// top level of its huge UMD bundle. The wasm build never takes those paths in
// a browser, so stub them out instead of pulling in browser polyfills.
config.resolve.fallback = {
    ...config.resolve.fallback,
    fs: false,
    path: false,
    crypto: false,
};
