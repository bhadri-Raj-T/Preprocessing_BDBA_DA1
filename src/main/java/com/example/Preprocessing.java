package com.example;
import tech.tablesaw.api.DoubleColumn;
import tech.tablesaw.api.IntColumn;
import tech.tablesaw.api.StringColumn;
import tech.tablesaw.api.Table;
import tech.tablesaw.columns.Column;
import tech.tablesaw.io.csv.CsvReadOptions;
import tech.tablesaw.plotly.Plot;
import tech.tablesaw.plotly.api.BoxPlot;

public class Preprocessing {
    public static void main(String[] args) throws Exception {
        CsvReadOptions options = CsvReadOptions.builder("src/main/resources/population.csv")
            .missingValueIndicator("â")
            .build();
        Table table = Table.read().usingOptions(options);

        System.out.println("Before Renaming:");
        System.out.println(table.columnNames());

        // Rename columns using column().setName()
        table.column("C0").setName("Index");
        table.column("#").setName("Rank");
        table.column("Country (or dependency)").setName("Country");
        table.column("Population 2026").setName("Population_2026");
        table.column("Yearly Change").setName("Yearly_Change");
        table.column("Net Change").setName("Net_Change");
        table.column("Density (P/Km)").setName("Density");
        table.column("Land Area (Km)").setName("Land_Area");
        table.column("Migrants (net)").setName("Migrants_Net");
        table.column("Fert. Rate").setName("Fertility_Rate");
        table.column("Median Age").setName("Median_Age");
        table.column("Urban Pop %").setName("Urban_Population_Percent");
        table.column("World Share").setName("World_Share");
        
        System.out.println("After Renaming:");
        System.out.println(table.columnNames());

        System.out.println("Column renaming done ✔");

        /*
        *  - Encoding issue (â → negative values)
        *  - Missing values represented as "-"
        *  - Removal of commas
        *  - Removal of % symbol for percentage columns
        */

        String[] numericStringColumns = {
                "Net_Change",
                "Migrants_Net",
                "Yearly_Change"
        };

        for (String colName : numericStringColumns) {
            StringColumn strCol = table.stringColumn(colName);
            DoubleColumn numCol = DoubleColumn.create(colName);

            boolean isPercentage = colName.equals("Yearly_Change");

            for (int i = 0; i < strCol.size(); i++) {
                String val = strCol.get(i);

                // Step 1: Detect missing values
                if (val == null || val.trim().equals("-") || val.trim().isEmpty()) {
                    numCol.appendMissing();
                    continue;
                }

                // Step 2: Handle encoding-based negative sign
                boolean isNegative = val.contains("â");

                // Step 3: Clean unwanted symbols
                val = val.replace("â", "")
                        .replace(",", "")
                        .trim();

                if (isPercentage) {
                    val = val.replace("%", "");
                }

                // Step 4: Convert to numeric value
                double number = Double.parseDouble(val);

                if (isNegative) {
                    number = -number;
                }

                numCol.append(number);
            }

            // Step 5: Replace original string column
            table.removeColumns(colName);
            table.addColumns(numCol);
        }

        // Show table structure (formatted info)
        System.out.println("Table Structure:");
        System.out.println(table.structure());

        // Show first 5 rows (HEAD)
        System.out.println("\nTable Head:");
        System.out.println(table.first(5));

        // -------- COUNT NA VALUES --------
        System.out.println("Before removing null values:");
        StringColumn columnNames = StringColumn.create("Column");
        IntColumn missingCounts = IntColumn.create("Missing_Count");

        for (Column<?> column : table.columns()) {
            columnNames.append(column.name());
            missingCounts.append(column.countMissing());
        }

        Table missingSummary = Table.create(
                "Missing Values Summary",
                columnNames,
                missingCounts
        );
        System.out.println("\nMissing Values Count:");
        System.out.println(missingSummary);

        /*
        * Removing rows that contain missing values
        * in selected important columns.
        */

        String[] numericColumns = {
                "Fertility_Rate",
                "Median_Age",
                "Urban_Population_Percent",
                "Migrants_Net"
        };

        for (String colName : numericColumns) {
            Column<?> col = table.column(colName);

            // Only numeric columns support mean()
            if (col instanceof DoubleColumn) {
                DoubleColumn numCol = (DoubleColumn) col;
                // Skip columns without missing values
                if (numCol.countMissing() > 0) {
                    double meanValue = numCol.mean();
                    // Replace missing values with mean
                    numCol.set(numCol.isMissing(), meanValue);
                }
            }
        }


        System.out.println("After removing null values:");
        StringColumn columnNames1 = StringColumn.create("Column");
        IntColumn missingCounts1 = IntColumn.create("Missing_Count");

        for (Column<?> column : table.columns()) {
            columnNames.append(column.name());
            missingCounts.append(column.countMissing());
        }
        for (Column<?> column : table.columns()) {
            columnNames1.append(column.name());
            missingCounts1.append(column.countMissing());
        }

        Table missingSummaryafter = Table.create(
                "Missing Values Summary",
                columnNames1,
                missingCounts1
        );
        System.out.println("\nMissing Values Count:");
        System.out.println(missingSummaryafter);


        // -------- VISUALIZATION (BAR CHART) --------
        Plot.show(
            BoxPlot.create(
                "Missing Values per Column",
                missingSummary,
                "Column",
                "Missing_Count"
            )
        );

        IntColumn dummy = IntColumn.create("Dummy", table.rowCount());
        dummy.set(1,1);
        table.addColumns(dummy);

        table.write().csv("src/main/resources/population_preprocessed.csv");
    }
}
