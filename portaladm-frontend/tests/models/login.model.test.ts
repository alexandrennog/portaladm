import { describe, expect, it } from "vitest";
import { emptyLoginState, validateLogin } from "@/src/models/login.model";

describe("validateLogin", () => {
  it("aceita email e senha preenchidos", () => {
    expect(validateLogin({ email: "voce@empresa.com.br", password: "x" })).toEqual({});
  });

  it.each(["", "sem-arroba", "a@b", "a b@c.com", "@x.com", "a@.com ", "a@b.c om"])("recusa o email %j", (email) => {
    expect(validateLogin({ email, password: "x" }).email).toBe("Informe um email válido.");
  });

  it("recusa email com mais de 200 caracteres", () => {
    expect(validateLogin({ email: `${"a".repeat(195)}@x.com`, password: "x" }).email).toBeDefined();
    expect(validateLogin({ email: `${"a".repeat(190)}@x.com`, password: "x" }).email).toBeUndefined();
  });

  it("recusa senha vazia ou com mais de 200 caracteres", () => {
    expect(validateLogin({ email: "a@b.com", password: "" }).password).toBe("Informe a sua senha.");
    expect(validateLogin({ email: "a@b.com", password: "x".repeat(201) }).password).toBeDefined();
    expect(validateLogin({ email: "a@b.com", password: "x".repeat(200) }).password).toBeUndefined();
  });

  it("não impõe tamanho mínimo de senha (quem decide é a API)", () => {
    expect(validateLogin({ email: "a@b.com", password: "1" })).toEqual({});
  });

  it("aponta os dois campos de uma vez", () => {
    expect(Object.keys(validateLogin({ email: "", password: "" })).sort()).toEqual(["email", "password"]);
  });

  it("o estado inicial do formulário está limpo", () => {
    expect(emptyLoginState).toEqual({ status: "idle", feedback: "", errors: {}, email: "" });
  });
});
