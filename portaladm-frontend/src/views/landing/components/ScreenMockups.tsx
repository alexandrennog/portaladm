import Image from "next/image";
import type { LandingImage } from "@/src/models/landing.model";

const positions = [
  "top-0 left-0 w-[76%]",
  "top-[27%] left-[11%] w-[82%]",
  "top-[40%] left-[34%] w-[62%]",
];

/** Telas ilustradas do sistema, empilhadas em perspectiva. */
export function ScreenMockups({ screens }: { screens: LandingImage[] }) {
  return (
    <figure className="w-full">
      <div className="relative aspect-[6/5] w-full">
        {screens.map((screen, index) => (
        <Image
          key={screen.src}
          {...screen}
          alt={screen.alt}
          loading="eager"
          sizes="(min-width: 1024px) 640px, 90vw"
          className={`absolute h-auto rounded-xl border-l-8 border-slate-300 bg-white shadow-2xl [transform:perspective(1600px)_rotateY(-14deg)_rotateX(3deg)_rotate(-3deg)] ${positions[index]}`}
        />
      ))}
      </div>
      <figcaption className="mt-2 text-right text-xs text-white/50">Telas ilustrativas, com dados de exemplo</figcaption>
    </figure>
  );
}
