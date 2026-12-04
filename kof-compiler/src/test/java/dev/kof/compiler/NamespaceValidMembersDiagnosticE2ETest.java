package dev.kof.compiler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/** GITHUB #1192: the SEM025 of an UNKNOWN namespace member must NAME the
 *  catalog (the valid members) — a bare "Cannot resolve method 'env' on
 *  namespace 'config'" hides whether `env` exists with another arity. The
 *  message now lists the namespace's valid members (the same law the
 *  process/shell/ssh branches already follow), so the user sees that `env`
 *  EXISTS and the mistake is the ARITY/type of the call.
 *
 *  <p>Also pins the second #1192 friction: a 2-arg `config.env(key, def)`
 *  (the Python os.getenv shape) refuses with SEM025 that names `env` — the
 *  single-arg contract is the documented one (`config.str(key, default)`
 *  is the typed default face). */
class NamespaceValidMembersDiagnosticE2ETest {

    @TempDir
    Path tmp;

    /** The unknown member's SEM025 names the VALID members of the namespace. */
    @Test
    void unknownMemberNamesTheCatalog() throws Exception {
        String d = diagOf("nsCatalog",
                "main() { println(config.definitely_not_a_thing(\"x\")) }");
        assertTrue(d.contains("SEM025"), "esperava SEM025, veio: " + d);
        assertTrue(d.contains("(valid: get, env, has, str, int, long, bool, required)"),
                "a mensagem deve listar o catálogo do namespace: " + d);
    }

    /** The #1192 exact shape: `config.env(key, default)` (2 args) refuses
     *  naming `env` — the arity, not the member, is the mistake. */
    @Test
    void twoArgEnvRefusesNamingEnv() throws Exception {
        String d = diagOf("envArity",
                "main() { println(config.env(\"HOME\", \"/tmp\")) }");
        assertTrue(d.contains("SEM025"), "esperava SEM025, veio: " + d);
        assertTrue(d.contains("'env'"), "a mensagem deve nomear o membro: " + d);
    }

    /** The legal 1-arg face keeps compiling clean (no regression). */
    @Test
    void oneArgEnvCompilesClean() throws Exception {
        String d = diagOf("envOk",
                "main() { var v = config.env(\"HOME\")  println(v != null) }");
        assertTrue(d.isEmpty(), "config.env(String) compila limpo, veio: " + d);
    }

    private String diagOf(String tag, String src) throws Exception {
        Path file = tmp.resolve(tag + "/Main.kf");
        Files.createDirectories(file.getParent());
        Files.writeString(file, src);
        return String.join("\n", new CompilerDriver()
                .compile(file, tmp.resolve("out-" + tag), Target.JVM)
                .diagnostics().getDiagnostics().stream().map(Object::toString).toList());
    }
}
