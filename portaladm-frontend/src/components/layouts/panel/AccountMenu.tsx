import { signOut } from "@/src/controllers/auth.controller";
import { getCurrentUser } from "@/src/services/auth";

/** Nome de quem está logado e o botão Sair. Lê a sessão, então fica dentro de <Suspense> no layout. */
export async function AccountMenu() {
  const user = await getCurrentUser().catch(() => null);
  if (!user) return null;

  return (
    <div className="flex items-center gap-3">
      <span className="hidden max-w-48 truncate text-sm text-white/70 sm:block" title={user.email}>
        {user.name}
      </span>
      <span aria-hidden="true" className="flex size-9 items-center justify-center rounded-full bg-white/10 text-sm font-bold">
        {user.name.charAt(0).toUpperCase()}
      </span>
      <form action={signOut}>
        <button
          type="submit"
          className="h-9 cursor-pointer rounded-lg border border-white/20 px-3 text-sm font-semibold text-white/80 transition hover:bg-white/10 hover:text-white"
        >
          Sair
        </button>
      </form>
    </div>
  );
}
