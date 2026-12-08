import type { AnchorHTMLAttributes, ReactNode } from "react";

import { navigate } from "@/lib/router";
import { cn } from "@/lib/utils";

type LinkProps = {
  to: string;
  children: ReactNode;
} & Omit<AnchorHTMLAttributes<HTMLAnchorElement>, "href">;

/** Plain anchor that keeps middle-click/new-tab working but stays client-side. */
export function Link({ to, children, onClick, className, ...rest }: LinkProps) {
  return (
    <a
      href={to}
      className={cn(className)}
      onClick={(event) => {
        onClick?.(event);
        if (event.defaultPrevented) return;
        if (event.metaKey || event.ctrlKey || event.shiftKey || event.altKey) return;
        if (event.button !== 0) return;
        event.preventDefault();
        navigate(to);
      }}
      {...rest}
    >
      {children}
    </a>
  );
}
