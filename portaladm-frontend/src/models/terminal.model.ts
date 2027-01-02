export type Terminal = {
  id: string;
  customerId: string;
  store: string;
  name: string;
  version: string;
  /** null: o terminal ainda não se comunicou. */
  lastSeen: string | null;
  online: boolean;
};

export type TerminalRow = Terminal & { customerName: string };
