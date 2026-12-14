package com.dungeonarena.rule;

import com.dungeonarena.combat.DamageCalculator;
import com.dungeonarena.combat.RandomGenerator;
import com.dungeonarena.core.BattleContext;
import com.dungeonarena.entity.Hero;
import com.dungeonarena.entity.HeroClass;
import com.dungeonarena.entity.TrainingDummy;
import com.dungeonarena.skill.ActionResult;
import com.dungeonarena.skill.AttackAction;
import com.dungeonarena.skill.FireballSkill;

import java.lang.reflect.Method;

/**
 * Benchmark perbandingan overhead performa pemanggilan langsung vs Reflection API.
 * [KONSEP] Bagian 3 – Overhead performa refleksi: membandingkan 1.000.000 iterasi antara
 * (a) panggilan langsung lewat interface {@link AttackAction},
 * (b) {@link Method#invoke} dengan objek {@code Method} yang sudah di-cache, dan
 * (c) refleksi penuh per iterasi ({@code getAnnotation} + {@code getMethod} + {@code invoke}).
 *
 * <p>Jalankan dengan:
 * {@code java -cp target/classes com.dungeonarena.rule.ReflectionBenchmark}
 */
public final class ReflectionBenchmark {

    private static final int WARMUP_ITERATIONS = 50_000;
    private static final int BENCHMARK_ITERATIONS = 1_000_000;

    private ReflectionBenchmark() {
    }

    public static void main(String[] args) throws Exception {
        AttackAction skill = new FireballSkill();
        Method cachedMethod = skill.getClass().getMethod("execute", BattleContext.class);

        Hero attacker = new Hero("Aria", HeroClass.MAGE, 70, 10, 5, 10, 60);
        TrainingDummy target = new TrainingDummy(Integer.MAX_VALUE);
        RandomGenerator fixedRng = new FixedRandomGenerator();
        DamageCalculator calculator = new DamageCalculator(fixedRng);
        BattleContext context = new BattleContext(attacker, target, calculator);

        // Warm-up agar JIT compiler melakukan kompilasi awal sebelum pengukuran
        long warmupSink = 0L;
        warmupSink += runDirect(skill, context, WARMUP_ITERATIONS);
        warmupSink += runCachedInvoke(skill, cachedMethod, context, WARMUP_ITERATIONS);
        warmupSink += runFullReflectionPerTurn(skill, context, WARMUP_ITERATIONS);

        long t1Start = System.nanoTime();
        long directSink = runDirect(skill, context, BENCHMARK_ITERATIONS);
        long directNanos = System.nanoTime() - t1Start;

        long t2Start = System.nanoTime();
        long cachedSink = runCachedInvoke(skill, cachedMethod, context, BENCHMARK_ITERATIONS);
        long cachedNanos = System.nanoTime() - t2Start;

        long t3Start = System.nanoTime();
        long fullSink = runFullReflectionPerTurn(skill, context, BENCHMARK_ITERATIONS);
        long fullNanos = System.nanoTime() - t3Start;

        double directMs = directNanos / 1_000_000.0;
        double cachedMs = cachedNanos / 1_000_000.0;
        double fullMs = fullNanos / 1_000_000.0;

        System.out.println("=== Benchmark Overhead Reflection API ===");
        System.out.printf("JVM       : Java %s (%s)%n",
                System.getProperty("java.version"), System.getProperty("java.vm.name"));
        System.out.printf("OS        : %s (%s)%n",
                System.getProperty("os.name"), System.getProperty("os.arch"));
        System.out.printf("Warm-up   : %,d iterasi per skenario%n", WARMUP_ITERATIONS);
        System.out.printf("Pengukuran: %,d iterasi per skenario%n%n", BENCHMARK_ITERATIONS);

        System.out.printf("%-44s | %10s | %10s | %8s%n",
                "Skenario", "Total (ms)", "ns / op", "Rasio");
        System.out.println("---------------------------------------------+------------+------------+---------");
        System.out.printf("%-44s | %10.2f | %10.1f | %7.2fx%n",
                "1. Panggilan langsung (skill.execute)",
                directMs, (double) directNanos / BENCHMARK_ITERATIONS, 1.0);
        System.out.printf("%-44s | %10.2f | %10.1f | %7.2fx%n",
                "2. Method.invoke (Method ter-cache)",
                cachedMs, (double) cachedNanos / BENCHMARK_ITERATIONS, cachedMs / directMs);
        System.out.printf("%-44s | %10.2f | %10.1f | %7.2fx%n",
                "3. Refleksi penuh/turn (getAnnot+Method+inv)",
                fullMs, (double) fullNanos / BENCHMARK_ITERATIONS, fullMs / directMs);

        System.out.printf("%nChecksum (anti-DCE): %d%n", warmupSink + directSink + cachedSink + fullSink);
        System.out.println("Catatan: Hasil bervariasi bergantung pada spesifikasi mesin, beban CPU, dan optimasi JIT.");
    }

    private static long runDirect(AttackAction skill, BattleContext ctx, int iterations) {
        long sum = 0L;
        for (int i = 0; i < iterations; i++) {
            ActionResult result = skill.execute(ctx);
            sum += result.totalHpReduced();
        }
        return sum;
    }

    private static long runCachedInvoke(AttackAction skill, Method executeMethod,
                                        BattleContext ctx, int iterations) throws Exception {
        long sum = 0L;
        for (int i = 0; i < iterations; i++) {
            ActionResult result = (ActionResult) executeMethod.invoke(skill, ctx);
            sum += result.totalHpReduced();
        }
        return sum;
    }

    private static long runFullReflectionPerTurn(AttackAction skill, BattleContext ctx,
                                                 int iterations) throws Exception {
        long sum = 0L;
        for (int i = 0; i < iterations; i++) {
            Class<?> clazz = skill.getClass();
            SkillRule rule = clazz.getAnnotation(SkillRule.class);
            Method method = clazz.getMethod("execute", BattleContext.class);
            ActionResult result = (ActionResult) method.invoke(skill, ctx);
            sum += result.totalHpReduced() + rule.manaCost();
        }
        return sum;
    }

    /** Generator deterministik ringan agar pengukuran tidak tercampur overhead java.util.Random. */
    private static final class FixedRandomGenerator implements RandomGenerator {
        @Override
        public double nextDouble() {
            return 0.5;
        }

        @Override
        public int nextInt(int bound) {
            return 0;
        }
    }
}
