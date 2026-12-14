export function Logo({ brand, inverted = false }: { brand: string; inverted?: boolean }) {
  return (
    <span className="flex items-center gap-2 text-lg font-bold">
      <span
        aria-hidden="true"
        className={`flex size-10 items-center justify-center rounded-lg ${
          inverted ? "bg-white text-navy" : "bg-brand text-white"
        }`}
      >
        {brand.charAt(0)}
      </span>
      {brand}
    </span>
  );
}
