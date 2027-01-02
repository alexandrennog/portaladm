import { describe, expect, it } from "vitest";
import { buildPayload, fieldsFor, isResource, resourcePath, resources, toFormValues } from "@/src/models/crud.model";

const customers = [{ value: "c1", label: "Aurora" }];

describe("resources", () => {
  it("reconhece só os cadastros conhecidos", () => {
    for (const resource of resources) expect(isResource(resource)).toBe(true);
    for (const bad of ["", "admin", "customers/1", "../user", null, undefined, 7]) expect(isResource(bad)).toBe(false);
  });

  it("usuários ficam em /user; os demais, no plural", () => {
    expect(resourcePath("users")).toBe("/user");
    expect(resourcePath("licenses")).toBe("/licenses");
  });
});

describe("fieldsFor", () => {
  it("cliente só aparece ao criar licença, terminal e backup", () => {
    for (const resource of ["licenses", "terminals", "backups"] as const) {
      expect(fieldsFor(resource, "create", customers).map((f) => f.name)).toContain("customerId");
      expect(fieldsFor(resource, "edit", customers).map((f) => f.name)).not.toContain("customerId");
    }
  });

  it("senha só ao criar usuário", () => {
    expect(fieldsFor("users", "create").map((f) => f.name)).toEqual(["name", "email", "password"]);
    expect(fieldsFor("users", "edit").map((f) => f.name)).toEqual(["name", "email"]);
  });

  it("a lista de clientes vira as opções do campo", () => {
    const field = fieldsFor("licenses", "create", customers).find((f) => f.name === "customerId");
    expect(field?.options).toEqual(customers);
  });

  it("situação do backup e do lead usa os valores da API", () => {
    const backup = fieldsFor("backups", "create", customers).find((f) => f.name === "status");
    expect(backup?.options?.map((o) => o.value)).toEqual(["success", "local-only", "failed"]);
    const lead = fieldsFor("leads", "create").find((f) => f.name === "status");
    expect(lead?.options?.map((o) => o.value)).toEqual(["new", "contacted", "demo", "won", "lost"]);
  });
});

describe("toFormValues", () => {
  it("converte a linha em texto; data e hora sem segundos", () => {
    const fields = fieldsFor("backups", "edit");
    expect(toFormValues(fields, { at: "2026-12-17T17:56:00", kind: "Manual", sizeMb: 48.7, status: "success", extra: "x" })).toEqual({
      at: "2026-12-17T17:56",
      kind: "Manual",
      sizeMb: "48.7",
      status: "success",
    });
  });

  it("campo ausente ou nulo vira texto vazio", () => {
    expect(toFormValues(fieldsFor("customers", "create"), { name: "A", since: null })).toEqual({ name: "A", city: "", contact: "", email: "", since: "" });
    expect(toFormValues(fieldsFor("customers", "create"))).toEqual({ name: "", city: "", contact: "", email: "", since: "" });
  });
});

describe("buildPayload", () => {
  it("só passam os campos conhecidos (nada de id, status calculado, etc.)", () => {
    const payload = buildPayload("licenses", "edit", { plan: "Rede", terminalLimit: "5", expiresAt: "2028-01-01", id: "x", key: "hack", blocked: "true", customerId: "outro" });
    expect(payload).toEqual({ plan: "Rede", terminalLimit: 5, expiresAt: "2028-01-01" });
  });

  it("número vazio ou inválido vira null, para a API explicar o erro", () => {
    expect(buildPayload("licenses", "edit", { plan: "Rede", terminalLimit: "", expiresAt: "2028-01-01" }).terminalLimit).toBeNull();
    expect(buildPayload("licenses", "edit", { plan: "Rede", terminalLimit: "abc", expiresAt: "2028-01-01" }).terminalLimit).toBeNull();
    expect(buildPayload("backups", "edit", { sizeMb: "12,5" }).sizeMb).toBeNull();
    expect(buildPayload("backups", "edit", { sizeMb: "0" }).sizeMb).toBe(0);
  });

  it("campo opcional vazio vira null; obrigatório continua texto vazio", () => {
    const payload = buildPayload("customers", "create", { name: " ", city: "", contact: "", email: "", since: "" });
    expect(payload).toEqual({ name: "", city: "", contact: "", email: "", since: null });
    expect(buildPayload("backups", "edit", { at: "" }).at).toBeNull();
  });

  it("apara espaços, mas não mexe na senha", () => {
    expect(buildPayload("users", "create", { name: "  Ana ", email: " a@x.test ", password: "  segredo 1  " })).toEqual({
      name: "Ana",
      email: "a@x.test",
      password: "  segredo 1  ",
    });
  });

  it("valores que não são texto não quebram", () => {
    expect(buildPayload("customers", "create", { name: { a: 1 }, city: 5, contact: null })).toMatchObject({ name: "", city: "", contact: "" });
  });
});
