function fillJunit(trendConfiguration, jsonConfiguration) {
  const yAxisFromZero = jsonConfiguration['yAxisFromZero'];
  trendConfiguration.find('#ct-test-report-y-axis-from-zero').prop('checked', !!yAxisFromZero);
}

function saveJunit(trendConfiguration) {
  return {
    'yAxisFromZero': trendConfiguration.find('#ct-test-report-y-axis-from-zero').is(':checked')
  };
}

echartsJenkinsApi.configureTrend('ctTestReport', fillJunit, saveJunit);
