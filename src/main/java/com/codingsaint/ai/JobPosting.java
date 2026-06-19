package com.codingsaint.ai;

record JobPosting(
        String title,
        String company,
        String location,
        java.util.List<String> requirements,
        String salaryRange
) {}