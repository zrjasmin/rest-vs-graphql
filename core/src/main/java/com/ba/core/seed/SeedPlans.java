package com.ba.core.seed;

public final class SeedPlans {

    private SeedPlans() {}

    public static SeedPlan small(long seed) {
        return new SeedPlan(
                "small",
                2,
                10,
                5,
                5,
                3,
                5,
                4,
                seed
        );
    }

    public static SeedPlan medium(long seed) {
        return new SeedPlan(
                "medium",
                5,      // instructors
                150,    // students (=> total users = 155)
                30,     // courses total
                10,     // lessons per course  (30*10 = 300)
                5,      // assignments per lesson (300*5 = 1500)
                50,     // students per course (30*50 = 1500 enrollments)
                40,     // submissions per assignment (40/50 = 0.8)
                seed
        );
    }


}
