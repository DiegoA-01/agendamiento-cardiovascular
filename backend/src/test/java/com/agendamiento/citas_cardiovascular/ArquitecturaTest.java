package com.agendamiento.citas_cardiovascular;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import com.tngtech.archunit.core.importer.ImportOption.DoNotIncludeTests;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

/** Límites del monolito modular. */
@AnalyzeClasses(packages = "com.agendamiento.citas_cardiovascular", importOptions = DoNotIncludeTests.class)
class ArquitecturaTest {

    @ArchTest
    static final ArchRule modulosSinCiclos =
            slices().matching("com.agendamiento.citas_cardiovascular.(*)..").should().beFreeOfCycles();

    @ArchTest
    static final ArchRule repositorioDeMedicoEsPrivado = soloLoUsaSuModulo("medico");

    @ArchTest
    static final ArchRule repositorioDeHorarioEsPrivado = soloLoUsaSuModulo("horario");

    @ArchTest
    static final ArchRule repositorioDeCitaEsPrivado = soloLoUsaSuModulo("cita");

    private static ArchRule soloLoUsaSuModulo(String modulo) {
        String paquete = "com.agendamiento.citas_cardiovascular." + modulo;
        return classes().that().resideInAPackage(paquete + ".repository..")
                .should().onlyBeAccessed().byAnyPackage(paquete + ".service..", paquete + ".repository..");
    }
}
