export type Terminal = {
  id: string;
  customerId: string;
  store: string;
  name: string;
  version: string;
  lastSeen: string;
  online: boolean;
};

export type TerminalRow = Terminal & { customerName: string };
