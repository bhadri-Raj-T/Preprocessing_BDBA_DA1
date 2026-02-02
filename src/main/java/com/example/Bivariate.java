package com.example;
import tech.tablesaw.api.DoubleColumn;
import tech.tablesaw.api.StringColumn;
import tech.tablesaw.api.Table;
import tech.tablesaw.io.csv.CsvReadOptions;
import tech.tablesaw.plotly.Plot;
import tech.tablesaw.plotly.api.LinePlot;
import tech.tablesaw.plotly.api.ScatterPlot;
public class Bivariate {
    public static void main(String[] args) throws Exception {
        CsvReadOptions options = CsvReadOptions.builder("src/main/resources/population_preprocessed.csv")
            .build();
        Table table = Table.read().usingOptions(options);

        //Bivariate analysis - Scatter Plots
        Plot.show(ScatterPlot.create("Fertility Rate vs Median Age",table,"Median_Age","Fertility_Rate"));
        Plot.show(ScatterPlot.create("Population vs Density",table,"Population_2026","Density"));
        Plot.show(ScatterPlot.create("Urban Population % vs Fertility Rate",table,"Urban_Population_Percent","Fertility_Rate"));


        //Bivariate analysis - Correlation

        // Select numeric columns for correlation
        String[] cols = {
                "Population_2026",
                "Density",
                "Fertility_Rate",
                "Median_Age",
                "Urban_Population_Percent",
                "Migrants_Net"
        };

        // Create correlation table
        Table correlationTable = Table.create("Correlation Matrix");

        // First column (row headers)
        StringColumn rowNames = StringColumn.create("Variable");
        for (String col : cols) {
            rowNames.append(col);
        }
        correlationTable.addColumns(rowNames);

        // Compute Pearson correlation
        for (String colX : cols) {
            DoubleColumn corrCol = DoubleColumn.create(colX);

            for (String colY : cols) {
                // FIX: Use numberColumn().asDoubleColumn() to handle both Int and Double inputs safely
                double corr = table.numberColumn(colX).asDoubleColumn()
                                .pearsons(table.numberColumn(colY).asDoubleColumn());
                corrCol.append(corr);
            }

            correlationTable.addColumns(corrCol);
        }

        // Display correlation table
        System.out.println("\nCorrelation Table:");
        System.out.println(correlationTable);



        //Bivariate analysis - Lineplot
        Plot.show(
            LinePlot.create(
                "Rank vs Population",
                table.sortAscendingOn("Rank"),
                "Rank",
                "Population_2026"
            )
        );
    }
}