package com.campus.util;

import java.util.LinkedHashMap;
import java.util.Map;

public final class SchedulePeriodUtil {

    public static final String GRID_START_TIME = "08:20";
    public static final String GRID_END_TIME = "22:30";

    private static final Map<Integer, PeriodSlot> PERIODS = new LinkedHashMap<>();

    static {
        PERIODS.put(1, new PeriodSlot(1, "第1节", "08:20", "09:05"));
        PERIODS.put(2, new PeriodSlot(2, "第2节", "09:15", "10:00"));
        PERIODS.put(3, new PeriodSlot(3, "第3节", "10:10", "10:55"));
        PERIODS.put(4, new PeriodSlot(4, "第4节", "11:05", "11:50"));
        PERIODS.put(5, new PeriodSlot(5, "中午第1节", "12:00", "13:00"));
        PERIODS.put(6, new PeriodSlot(6, "中午第2节", "13:00", "14:00"));
        PERIODS.put(7, new PeriodSlot(7, "第5节", "14:00", "14:45"));
        PERIODS.put(8, new PeriodSlot(8, "第6节", "14:55", "15:40"));
        PERIODS.put(9, new PeriodSlot(9, "第7节", "15:50", "16:35"));
        PERIODS.put(10, new PeriodSlot(10, "第8节", "16:45", "17:30"));
        PERIODS.put(11, new PeriodSlot(11, "第9节", "19:00", "19:45"));
        PERIODS.put(12, new PeriodSlot(12, "第10节", "19:55", "20:40"));
        PERIODS.put(13, new PeriodSlot(13, "第11节", "20:50", "21:35"));
        PERIODS.put(14, new PeriodSlot(14, "第12节", "21:45", "22:30"));
    }

    private SchedulePeriodUtil() {
    }

    public static String buildPeriodPrompt() {
        StringBuilder builder = new StringBuilder();
        for (PeriodSlot slot : PERIODS.values()) {
            builder.append(slot.period)
                .append("=")
                .append(slot.label)
                .append(" ")
                .append(slot.startTime)
                .append("-")
                .append(slot.endTime)
                .append("; ");
        }
        return builder.toString().trim();
    }

    public static void applyPeriodTimes(Map<String, Object> course) {
        Integer startPeriod = toInteger(firstNonEmpty(
            course.get("startPeriod"),
            course.get("start_period"),
            course.get("节次"),
            course.get("开始节次")
        ));
        Integer endPeriod = toInteger(firstNonEmpty(
            course.get("endPeriod"),
            course.get("end_period"),
            course.get("结束节次")
        ));
        if (endPeriod == null) {
            endPeriod = startPeriod;
        }
        if (startPeriod != null) {
            PeriodSlot start = PERIODS.get(startPeriod);
            if (start != null) {
                course.put("startTime", start.startTime);
            }
        }
        if (endPeriod != null) {
            PeriodSlot end = PERIODS.get(endPeriod);
            if (end != null) {
                course.put("endTime", end.endTime);
            }
        }
    }

    private static Integer toInteger(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        String text = value.toString().trim();
        if (text.matches("\\d+")) {
            return Integer.parseInt(text);
        }
        if (text.contains("中午") && text.contains("1")) return 5;
        if (text.contains("中午") && text.contains("2")) return 6;
        java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("(\\d+)").matcher(text);
        if (matcher.find()) {
            int num = Integer.parseInt(matcher.group(1));
            if (text.contains("中午")) {
                return num == 1 ? 5 : num == 2 ? 6 : null;
            }
            if (num >= 5 && num <= 12 && !text.contains("中午")) {
                return num + 2;
            }
            return num;
        }
        return null;
    }

    private static Object firstNonEmpty(Object... values) {
        for (Object value : values) {
            if (value != null && !value.toString().trim().isEmpty()) {
                return value;
            }
        }
        return null;
    }

    private static class PeriodSlot {
        private final int period;
        private final String label;
        private final String startTime;
        private final String endTime;

        private PeriodSlot(int period, String label, String startTime, String endTime) {
            this.period = period;
            this.label = label;
            this.startTime = startTime;
            this.endTime = endTime;
        }
    }
}
