package com.example;

import tech.tablesaw.api.Table;
import tech.tablesaw.io.csv.CsvReadOptions;
import tech.tablesaw.plotly.Plot;
import tech.tablesaw.plotly.api.BoxPlot;
import tech.tablesaw.plotly.api.Histogram;
import tech.tablesaw.plotly.api.VerticalBarPlot;

public class Univariate {
    public static void main(String[] args) throws Exception {
        CsvReadOptions options = CsvReadOptions.builder("src/main/resources/population_preprocessed.csv")
            .build();
        Table table = Table.read().usingOptions(options);
        //Univariate analysis - table
        System.out.println(table.summary());

        //Univariate analysis - Histogram
        Plot.show(Histogram.create("Population Distribution",table,"Population_2026"));
        Plot.show(Histogram.create("Fertility Rate Distribution", table, "Fertility_Rate"));
        Plot.show(Histogram.create("Median Age Distribution", table, "Median_Age"));
        Plot.show(Histogram.create("Yearly Change Distribution", table, "Yearly_Change"));

        //Univariate analysis - Boxplot
        Plot.show(BoxPlot.create("Population Boxplot",table,"Country","Population_2026"));
        Plot.show(BoxPlot.create("Density Boxplot",table,"Country","Density"));
        Plot.show(BoxPlot.create("Migrants_Net Boxplot",table,"Country","Migrants_Net"));
        Plot.show(BoxPlot.create("Net_Change Boxplot",table,"Country","Net_Change"));

        //Univariate analysis - Bar Chart
        Table top10 = table.sortDescendingOn("Population_2026").first(10);
        Plot.show(VerticalBarPlot.create("Top 10 Countries by Population",top10,"Country","Population_2026"));

    }
}
