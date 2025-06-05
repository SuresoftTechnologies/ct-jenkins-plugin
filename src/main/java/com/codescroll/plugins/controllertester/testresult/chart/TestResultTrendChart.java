package com.codescroll.plugins.controllertester.testresult.chart;

import static com.codescroll.plugins.controllertester.testresult.chart.TestResultTrendSeriesBuilder.ERROR_KEY;
import static com.codescroll.plugins.controllertester.testresult.chart.TestResultTrendSeriesBuilder.FAILED_KEY;
import static com.codescroll.plugins.controllertester.testresult.chart.TestResultTrendSeriesBuilder.PASSED_KEY;
import static com.codescroll.plugins.controllertester.testresult.chart.TestResultTrendSeriesBuilder.SKIPPED_KEY;

import java.util.List;

import com.codescroll.plugins.controllertester.testresult.Messages;
import com.codescroll.plugins.controllertester.testresult.model.TrendTestResultSummary;

import edu.hm.hafner.echarts.ChartModelConfiguration;
import edu.hm.hafner.echarts.LineSeries;
import edu.hm.hafner.echarts.LinesChartModel;
import edu.hm.hafner.echarts.LinesDataSet;
import edu.umd.cs.findbugs.annotations.NonNull;
import io.jenkins.plugins.echarts.JenkinsPalette;

public class TestResultTrendChart {
	
	public static final String Y_AXIS_FROM_ZERO_ID = "yAxisFromZero";

    public LinesChartModel create(final List<TrendTestResultSummary> results, final boolean isYAxisFromZero) {
        LinesDataSet dataset = new LinesDataSet();
        results.forEach(result -> dataset.add(result.getDisplayName(), result.toMap(), result.getBuildNumber()));

        return getLinesChartModel(dataset, isYAxisFromZero);
    }

    public LinesChartModel create(@NonNull final Iterable results, final ChartModelConfiguration configuration, final boolean isYAxisFromZero) {
        TestResultTrendSeriesBuilder builder = new TestResultTrendSeriesBuilder();
        LinesDataSet dataSet = builder.createDataSet(configuration, results);

        return getLinesChartModel(dataSet, isYAxisFromZero);
    }

    public LinesChartModel createFromTestObject(final Iterable results, final ChartModelConfiguration configuration, final boolean isYAxisFromZero) {
        TestObjectTrendSeriesBuilder builder = new TestObjectTrendSeriesBuilder();
        LinesDataSet dataSet = builder.createDataSet(configuration, results);

        return getLinesChartModel(dataSet, isYAxisFromZero);
    }

    private LinesChartModel getLinesChartModel(final LinesDataSet dataSet, final boolean isYAxisFromZero) {
        LinesChartModel model = new LinesChartModel(dataSet);
        if (isYAxisFromZero) {
        	model.setRangeMin(0);
        }

        LineSeries passed = new LineSeries(Messages.CaseResult_Status_Passed(),JenkinsPalette.GREEN.normal(),
                LineSeries.StackedMode.STACKED, LineSeries.FilledMode.FILLED);
        passed.addAll(dataSet.getSeries(PASSED_KEY));
        model.addSeries(passed);

        LineSeries failed = new LineSeries(Messages.CaseResult_Status_Failed(), JenkinsPalette.BLUE.normal(),
                LineSeries.StackedMode.STACKED, LineSeries.FilledMode.FILLED);
        failed.addAll(dataSet.getSeries(FAILED_KEY));
        model.addSeries(failed);

        LineSeries error = new LineSeries(Messages.CaseResult_Status_Error(), JenkinsPalette.RED.normal(),
        		LineSeries.StackedMode.STACKED, LineSeries.FilledMode.FILLED);
        error.addAll(dataSet.getSeries(ERROR_KEY));
        model.addSeries(error);

        LineSeries skipped = new LineSeries(Messages.CaseResult_Status_Skipped(), JenkinsPalette.ORANGE.normal(),
        		LineSeries.StackedMode.STACKED, LineSeries.FilledMode.FILLED);
        skipped.addAll(dataSet.getSeries(SKIPPED_KEY));
        model.addSeries(skipped);
        
        return model;
    }
}
