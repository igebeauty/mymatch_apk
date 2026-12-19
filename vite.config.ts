import fs from 'fs';
import path from 'path';
import { fileURLToPath } from 'url';
import { defineConfig, type UserConfig } from 'vite';

const ROOT_DIR = path.dirname(fileURLToPath(import.meta.url));
const STATIC_DIRS = ['css', 'js', 'img', 'translate', 'signs'];
const STATIC_FILES = ['index.html', 'robots.txt', 'sitemap.xml', 'CNAME'];

export default defineConfig((): UserConfig => {
  return {
    base: './',
    plugins: [
      {
        name: 'copy-static-site',
        apply: 'build',
        closeBundle(error?: Error): void {
          if (error) return;
          const distDir = path.resolve(ROOT_DIR, 'dist');
          if (!fs.existsSync(distDir)) {
            fs.mkdirSync(distDir, { recursive: true });
          }
          // Copy clean static entry files and folders verbatim so dist/ mirrors root
          for (const file of STATIC_FILES) {
            const srcFile = path.resolve(ROOT_DIR, file);
            if (fs.existsSync(srcFile)) {
              fs.copyFileSync(srcFile, path.resolve(distDir, file));
            }
          }
          for (const dir of STATIC_DIRS) {
            const src = path.resolve(ROOT_DIR, dir);
            const dest = path.resolve(distDir, dir);
            if (fs.existsSync(src)) {
              fs.cpSync(src, dest, { recursive: true, force: true });
            }
          }
        },
      },
    ],
    optimizeDeps: {
      entries: ['index.html'],
    },
    server: {
      port: 3000,
      host: '0.0.0.0',
      allowedHosts: true,
      hmr: process.env.DISABLE_HMR !== 'true',
      watch:
        process.env.DISABLE_HMR === 'true'
          ? null
          : { ignored: ['**/android-app/**', '**/builds/**'] },
    },
    preview: {
      port: 3000,
      host: '0.0.0.0',
      allowedHosts: true,
    },
  };
});
