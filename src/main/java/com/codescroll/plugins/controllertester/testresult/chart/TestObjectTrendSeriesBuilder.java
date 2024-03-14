package com.codescroll.plugins.controllertester.testresult.chart;

import edu.hm.hafner.echarts.SeriesBuilder;
import java.util.HashMap;
import java.util.Map;
import org.kohsuke.accmod.Restricted;
import org.kohsuke.accmod.restrictions.NoExternalUse;

import com.codescroll.plugins.controllertester.testresult.model.TestObject;

import static com.codescroll.plugins.controllertester.testresult.chart.TestResultTrendSeriesBuilder.FAILED_KEY;
import static com.codescroll.plugins.controllertester.testresult.chart.TestResultTrendSeriesBuilder.PASSED_KEY;
import static com.codescroll.plugins.controllertester.testresult.chart.TestResultTrendSeriesBuilder.SKIPPED_KEY;
import static com.codescroll.plugins.controllertester.testresult.chart.TestResultTrendSeriesBuilder.ERROR_KEY;
import static com.codescroll.plugins.controllertester.testresult.chart.TestResultTrendSeriesBuilder.TOTALS_KEY;

@Restricted(NoExternalUse.class)
public class TestObjectTrendSeriesBuilder extends SeriesBuilder<TestObject> {

    @Override
    protected Map<String, Integer> computeSeries(TestObject testObject) {
        Map<String, Integer> series = new HashMap<>();
        
        int totalCount = testObject.getTotalCount();
        int failCount = testObject.getFailCount();
        int skipCount = testObject.getSkipCount();
        int errorCount = testObject.getErrorCount();
        series.put(TOTALS_KEY, totalCount);
        series.put(PASSED_KEY, totalCount - failCount - skipCount - errorCount);
        series.put(FAILED_KEY, failCount);
        series.put(SKIPPED_KEY, skipCount);
        series.put(ERROR_KEY, errorCount);
        
        return series;
    }
}
