package org.jeecg.common.util;

/**
 * 坐标转换工具类
 */
public class GeoDistanceUtils {

    private static final double EARTH_RADIUS_KM = 6371.0;

    // 坐标转换参数
    private static final double PI = 3.1415926535897932384626;
    private static final double X_PI = PI * 3000.0 / 180.0;  // 百度坐标转换专用参数

    /**
     * 使用Haversine公式计算两点间距离
     * @param lat1 纬度1
     * @param lon1 经度1
     * @param lat2 纬度2
     * @param lon2 经度2
     * @return 距离（公里）
     */
    public static double haversineDistance(double lat1, double lon1, double lat2, double lon2) {
        // 将角度转为弧度
        double lat1Rad = Math.toRadians(lat1);
        double lon1Rad = Math.toRadians(lon1);
        double lat2Rad = Math.toRadians(lat2);
        double lon2Rad = Math.toRadians(lon2);

        // 差值
        double dLat = lat2Rad - lat1Rad;
        double dLon = lon2Rad - lon1Rad;

        // Haversine 公式
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(lat1Rad) * Math.cos(lat2Rad) *
                        Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return EARTH_RADIUS_KM * c; // 返回公里
    }

    /**
     * 高德/火星坐标(GCJ-02)转换为百度坐标(BD-09)
     * @param gcjLat 高德纬度
     * @param gcjLon 高德经度
     * @return 转换后的坐标数组，[纬度, 经度]
     */
    public static double[] gcj02ToBd09(double gcjLat, double gcjLon) {
        double x = gcjLon;
        double y = gcjLat;
        double z = Math.sqrt(x * x + y * y) + 0.00002 * Math.sin(y * X_PI);
        double theta = Math.atan2(y, x) + 0.000003 * Math.cos(x * X_PI);
        double bdLon = z * Math.cos(theta) + 0.0065;
        double bdLat = z * Math.sin(theta) + 0.006;
        return new double[]{bdLat, bdLon};
    }

    /**
     * 计算高德坐标转换为百度坐标后的距离
     * @param gcjLat 高德坐标纬度
     * @param gcjLon 高德坐标经度
     * @param bdLat 百度坐标纬度
     * @param bdLon 百度坐标经度
     * @return 距离（公里）
     */
    public static double distanceBetweenGcjAndBd(double gcjLat, double gcjLon, double bdLat, double bdLon) {
        // 将高德坐标转换为百度坐标
        double[] bdCoords = gcj02ToBd09(gcjLat, gcjLon);
        double convertedLat = bdCoords[0];
        double convertedLon = bdCoords[1];

        // 计算转换后的高德坐标与原始百度坐标之间的距离
        return haversineDistance(convertedLat, convertedLon, bdLat, bdLon);
    }

    public static void main(String[] args) {
        // 修正坐标顺序：高德坐标(纬度,经度) 金谷仓
        double currentLat = 37.783134;   // 纬度
        double currentLon = 112.586814;  // 经度

        // 目标位置：百度坐标(纬度,经度)  // 国安大厦
        double targetLat = 37.79044915715286;    // 纬度
        double targetLon = 112.54735449027305;   // 经度

        // 测试坐标转换
        double[] bdCoords = gcj02ToBd09(currentLat, currentLon);
        System.out.printf("高德坐标: (%.6f, %.6f)%n", currentLat, currentLon);
        System.out.printf("转换百度: (%.6f, %.6f)%n", bdCoords[0], bdCoords[1]);

        double distance = distanceBetweenGcjAndBd(currentLat, currentLon, targetLat, targetLon);
        System.out.printf("转换后计算距离：%.2f 公里%n", distance);
    }

}
