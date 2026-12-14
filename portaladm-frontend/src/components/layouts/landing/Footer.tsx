import Link from "next/link";
import { Logo } from "@/src/components/ui/Logo";
import type { LandingPageData } from "@/src/controllers/landing.controller";

type Props = Pick<LandingPageData, "site" | "navLinks" | "whatsappUrl">;

export function Footer({ site, navLinks, whatsappUrl }: Props) {
  return (
    <footer className="border-t border-white/10 bg-navy-deep pb-16 text-gray-300">
      <div className="container-page py-12">
        <div className="grid gap-10 sm:grid-cols-2 lg:grid-cols-4">
          <div>
            <div className="text-white">
              <Logo brand={site.brand} inverted />
            </div>
            <p className="mt-4">{site.tagline}</p>
          </div>
          <div>
            <h2 className="font-display font-semibold text-white">Links Rápidos</h2>
            <ul className="mt-4 space-y-2">
              {navLinks.map((link) => (
                <li key={link.href}>
                  <Link href={link.href} className="hover:text-white">
                    {link.label}
                  </Link>
                </li>
              ))}
            </ul>
          </div>
          <div>
            <h2 className="font-display font-semibold text-white">Contato</h2>
            <ul className="mt-4 space-y-2">
              <li>
                <a href={`mailto:${site.email}`} className="hover:text-white">
                  {site.email}
                </a>
              </li>
              <li>
                <a href={whatsappUrl} className="hover:text-white">
                  WhatsApp
                </a>
              </li>
            </ul>
          </div>
          <div>
            <h2 className="font-display font-semibold text-white">Redes Sociais</h2>
            <ul className="mt-4 flex gap-4 text-white">
              {site.social.map(({ label, href }) => (
                <li key={label}>
                  {href ? (
                    <a href={href} target="_blank" rel="noopener noreferrer">
                      {label}
                    </a>
                  ) : (
                    <span>{label}</span>
                  )}
                </li>
              ))}
            </ul>
          </div>
        </div>
        <p className="mt-10 border-t border-white/10 pt-8 text-center text-gray-400">
          © {site.copyrightYear} {site.brand}. Todos os direitos reservados.
        </p>
      </div>
    </footer>
  );
}
