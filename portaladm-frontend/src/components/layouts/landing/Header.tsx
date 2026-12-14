import Link from "next/link";
import { Logo } from "@/src/components/ui/Logo";
import type { NavLink } from "@/src/models/landing.model";

export function Header({ brand, links }: { brand: string; links: NavLink[] }) {
  return (
    <header id="topo" className="sticky top-0 z-20 border-b border-white/10 bg-navy text-white">
      <div className="container-page flex h-[72px] items-center justify-between gap-4">
        <Link href="/" aria-label={`${brand} - início`}>
          <Logo brand={brand} inverted />
        </Link>
        <nav aria-label="Principal" className="hidden gap-8 text-white/70 md:flex">
          {links.map((link) => (
            <Link key={link.href} href={link.href} className="hover:text-white">
              {link.label}
            </Link>
          ))}
        </nav>
      </div>
    </header>
  );
}
