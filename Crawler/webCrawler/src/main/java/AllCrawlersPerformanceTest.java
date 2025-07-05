import java.util.concurrent.TimeUnit;

//
public class AllCrawlersPerformanceTest {
    
    public static void testSinaOptimized() {
        System.out.println("=== 测试新浪网优化爬虫性能 ===");
        long startTime = System.currentTimeMillis();
        
        try {
            String result = sina_optimized.update();
            long endTime = System.currentTimeMillis();
            long duration = (endTime - startTime) / 1000;
            
            System.out.println("新浪网优化爬虫耗时: " + duration + " 秒");
            System.out.println("结果文件: " + result);
            
        } catch (Exception e) {
            System.err.println("新浪网优化爬虫测试失败: " + e.getMessage());
            e.printStackTrace();
        } finally {
            sina_optimized.shutdown();
        }
    }
    
    public static void testIfengOptimized() {
        System.out.println("=== 测试凤凰网优化爬虫性能 ===");
        long startTime = System.currentTimeMillis();
        
        try {
            String result = ifeng_optimized.update();
            long endTime = System.currentTimeMillis();
            long duration = (endTime - startTime) / 1000;
            
            System.out.println("凤凰网优化爬虫耗时: " + duration + " 秒");
            System.out.println("结果文件: " + result);
            
        } catch (Exception e) {
            System.err.println("凤凰网优化爬虫测试失败: " + e.getMessage());
            e.printStackTrace();
        } finally {
            ifeng_optimized.shutdown();
        }
    }
    
    public static void testPeopleOptimized() {
        System.out.println("=== 测试人民网优化爬虫性能 ===");
        long startTime = System.currentTimeMillis();
        
        try {
            String result = people_optimized.update();
            long endTime = System.currentTimeMillis();
            long duration = (endTime - startTime) / 1000;
            
            System.out.println("人民网优化爬虫耗时: " + duration + " 秒");
            System.out.println("结果文件: " + result);
            
        } catch (Exception e) {
            System.err.println("人民网优化爬虫测试失败: " + e.getMessage());
            e.printStackTrace();
        } finally {
            try {
                people_optimized.shutdown();
            } catch (Exception e) {
                System.err.println("关闭人民网爬虫时出现异常: " + e.getMessage());
            }
        }
    }
    
    public static void testChinaNewsOptimized() {
        System.out.println("=== 测试中国新闻网优化爬虫性能 ===");
        long startTime = System.currentTimeMillis();
        
        try {
            String result = chinaNews_optimized.update();
            long endTime = System.currentTimeMillis();
            long duration = (endTime - startTime) / 1000;
            
            System.out.println("中国新闻网优化爬虫耗时: " + duration + " 秒");
            System.out.println("结果文件: " + result);
            
        } catch (Exception e) {
            System.err.println("中国新闻网优化爬虫测试失败: " + e.getMessage());
            e.printStackTrace();
        } finally {
            chinaNews_optimized.shutdown();
        }
    }
    
    public static void testAllCrawlers() {
        System.out.println("开始所有爬虫性能测试...\n");
        
        // 测试新浪网
        testSinaOptimized();
        System.out.println("\n" + "=".repeat(50) + "\n");
        
        // 测试凤凰网
       testIfengOptimized();
        System.out.println("\n" + "=".repeat(50) + "\n");
        
        // 测试人民网
        testPeopleOptimized();
        System.out.println("\n" + "=".repeat(50) + "\n");
        
        // 测试中国新闻网
        testChinaNewsOptimized();
        
        System.out.println("\n所有爬虫性能测试完成！");
    }
    
    public static void main(String[] args) {
        testAllCrawlers();
    }
} 