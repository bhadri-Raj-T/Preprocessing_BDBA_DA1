package com.example;
import tech.tablesaw.api.StringColumn;
import tech.tablesaw.api.Table;
import tech.tablesaw.io.csv.CsvReadOptions;
import tech.tablesaw.plotly.Plot;
import tech.tablesaw.plotly.api.AreaPlot;
import tech.tablesaw.plotly.api.BubblePlot;
import tech.tablesaw.plotly.api.PiePlot;
import tech.tablesaw.plotly.api.Scatter3DPlot;
import tech.tablesaw.plotly.api.ScatterPlot;
import tech.tablesaw.plotly.api.VerticalBarPlot;


public class Multivariate {
    public static void main(String[] args) throws Exception {
        CsvReadOptions options = CsvReadOptions.builder("src/main/resources/population_preprocessed.csv")
            .build();
        Table table = Table.read().usingOptions(options);
        
        //Multivariate analysis - Bubble plot
        // 1. Data Prep: Create a Categorical Column for Coloring
        // We categorize countries based on Urban Population % for the visual grouping
        StringColumn urbanClass = StringColumn.create("Urban_Class", table.rowCount());

        for (int i = 0; i < table.rowCount(); i++) {
            double urbanPct = table.numberColumn("Urban_Population_Percent").getDouble(i);
            if (urbanPct > 75) {
                urbanClass.set(i, "High Urban");
            } else if (urbanPct > 45) {
                urbanClass.set(i, "Mixed");
            } else {
                urbanClass.set(i, "Rural");
            }
        }
        table.addColumns(urbanClass);


        // 2. Create the Bubble Plot
        // X: Median Age, Y: Fertility Rate, Size: Population, Color: Urban Class
        Plot.show(
            BubblePlot.create(
                "Demographics: Age vs Fertility (Size = Pop, Color = Urbanization)",
                table,
                "Median_Age",       // X-Axis
                "Fertility_Rate",   // Y-Axis
                "Population_2026",  // Bubble Size
                "Urban_Class"       // Bubble Color (Grouping)
            )
        );

        //Multivariate analysis - Scatter3DPlot
        Plot.show(
            Scatter3DPlot.create(
                    "3D Population Analysis",
                    table,
                    "Median_Age",
                    "Fertility_Rate",
                    "Urban_Population_Percent"
            )
        );

        
        Plot.show(
            ScatterPlot.create(
                "Migration vs Density (Colored by Urbanization)",
                table,
                "Density",
                "Migrants_Net",
                "Urban_Class"
            )
        );


        Table urbanBins = table.copy();

        StringColumn urbanLevel = StringColumn.create("Urban_Level");

        for (double v : urbanBins.doubleColumn("Urban_Population_Percent")) {
            if (v < 0.4)
                urbanLevel.append("Low");
            else if (v < 0.7)
                urbanLevel.append("Medium");
            else
                urbanLevel.append("High");
        }

        urbanBins.addColumns(urbanLevel);
        Table result = urbanBins
                .summarize("Fertility_Rate", tech.tablesaw.aggregate.AggregateFunctions.mean)
                .by("Urban_Level");

        System.out.println(result);

        Plot.show(
            VerticalBarPlot.create(
                "Average Fertility Rate by Urbanization Level",
                result,
                "Urban_Level",
                "Mean [Fertility_Rate]"
            )
        );



        //Multivariate analysis - Area plot
        Plot.show(
                AreaPlot.create(
                "Population by Rank",
                table.sortAscendingOn("Rank"),
                "Rank",
                "Population_2026"
            )
        );

        //Multivariate analysis - pie plot
        Table top5 = table.sortDescendingOn("Population_2026").first(5);
        Plot.show(
            PiePlot.create(
                "World Population Share (Top 5 Countries)",
                top5,
                "Country",
                "Population_2026"
            )
        );


    }
}