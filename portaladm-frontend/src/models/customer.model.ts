export type Customer = {
  id: string;
  name: string;
  city: string;
  contact: string;
  email: string;
  since: string;
};

export type CustomerRow = Customer & { licenseCount: number; terminalCount: number };
