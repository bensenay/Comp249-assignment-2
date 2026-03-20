//----------------------------------------------
// Assignment 2
// Written by: Benjamin Senay || 40341705
//----------------------------------------------

package visualization;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PiePlot;
import org.jfree.chart.renderer.category.LineAndShapeRenderer;
import org.jfree.chart.axis.CategoryAxis;
import org.jfree.chart.axis.ValueAxis;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartUtils;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

import service.SmartTravelService;
import travel.Trip;

import java.io.File;
import java.io.IOException;

// TripChartGenerator — generates 3 JFreeChart PNG charts from trip data.
// A2 version: takes a SmartTravelService instead of raw arrays (cleaner interface).
// Charts are saved to output/charts/ as PNG files for use in the dashboard.
public class TripChartGenerator {

    // applies the same Bookman Old Style fonts to every chart so they all look consistent
    private static void applyChartStyling(JFreeChart chart) {
        Font titleFont     = new Font("Bookman Old Style", Font.BOLD,   36);
        Font axisLabelFont = new Font("Bookman Old Style", Font.BOLD,   27);
        Font tickLabelFont = new Font("Bookman Old Style", Font.PLAIN,  18);
        Font legendFont    = new Font("Bookman Old Style", Font.BOLD,   23);
        Font pieLabelFont  = new Font("Bookman Old Style", Font.ITALIC, 23);

        chart.getTitle().setFont(titleFont);

        if (chart.getLegend() != null)
            chart.getLegend().setItemFont(legendFont);

        // category and line chart axis styling
        if (chart.getPlot() instanceof CategoryPlot) {
            CategoryPlot plot = (CategoryPlot) chart.getPlot();
            CategoryAxis domainAxis = plot.getDomainAxis();
            ValueAxis    rangeAxis  = plot.getRangeAxis();
            domainAxis.setLabelFont(axisLabelFont);
            domainAxis.setTickLabelFont(tickLabelFont);
            rangeAxis.setLabelFont(axisLabelFont);
            rangeAxis.setTickLabelFont(tickLabelFont);
        }

        // pie chart visual tweaks — cleaner look without borders and shadows
        if (chart.getPlot() instanceof PiePlot) {
            @SuppressWarnings("unchecked")
            PiePlot<String> plot = (PiePlot<String>) chart.getPlot();
            plot.setLabelFont(pieLabelFont);
            plot.setBackgroundPaint(Color.WHITE);
            plot.setOutlineVisible(false);
            plot.setSectionOutlinesVisible(false);
            plot.setShadowPaint(null);
            plot.setLabelBackgroundPaint(new Color(245, 245, 245, 180));
        }
    }

    // ---------- bar chart: total cost per trip ----------

    // each bar represents one trip; height = total cost (base + transport + accom)
    public static void generateCostBarChart(SmartTravelService service) throws IOException {
        Trip[] trips = service.getAllTrips();
        int count    = service.getTripCount();

        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        for (int i = 0; i < count; i++) {
            dataset.addValue(service.calculateTripTotal(i), "Total Cost", trips[i].getTripId());
        }

        JFreeChart chart = ChartFactory.createBarChart(
                "Trip Costs", "Trip ID", "Cost ($)", dataset);

        applyChartStyling(chart);

        // make sure the output directory exists before saving
        new File("output/charts").mkdirs();
        ChartUtils.saveChartAsPNG(new File("output/charts/trip_cost_bar_chart.png"), chart, 800, 600);
        System.out.println("[Charts] Bar chart saved.");
    }

    // ---------- pie chart: trips per destination ----------

    // each slice = a destination; size = how many trips went there
    public static void generateDestinationPieChart(SmartTravelService service) throws IOException {
        Trip[] trips = service.getAllTrips();
        int count    = service.getTripCount();

        DefaultPieDataset<String> dataset = new DefaultPieDataset<>();

        // count trips per destination — manual counting since no HashMap allowed
        for (int i = 0; i < count; i++) {
            String dest = trips[i].getDestination();
            if (dataset.getIndex(dest) != -1) {
                // destination already in dataset — increment its count
                double val = dataset.getValue(dest).doubleValue();
                dataset.setValue(dest, val + 1);
            } else {
                // first time we see this destination
                dataset.setValue(dest, 1);
            }
        }

        JFreeChart chart = ChartFactory.createPieChart(
                "Trips per Destination", dataset, true, true, false);

        applyChartStyling(chart);

        new File("output/charts").mkdirs();
        ChartUtils.saveChartAsPNG(new File("output/charts/trips_per_destination_pie.png"), chart, 800, 600);
        System.out.println("[Charts] Pie chart saved.");
    }

    // ---------- line chart: trip duration ----------

    // each point on the line = one trip; y-axis = how many days the trip lasted
    public static void generateDurationLineChart(SmartTravelService service) throws IOException {
        Trip[] trips = service.getAllTrips();
        int count    = service.getTripCount();

        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        for (int i = 0; i < count; i++) {
            dataset.addValue(trips[i].getDurationInDays(), "Duration (days)", trips[i].getTripId());
        }

        JFreeChart chart = ChartFactory.createLineChart(
                "Trip Duration", "Trip ID", "Duration (days)", dataset);

        applyChartStyling(chart);

        // magenta line with visible data points — same style as A1
        CategoryPlot plot = chart.getCategoryPlot();
        LineAndShapeRenderer renderer = (LineAndShapeRenderer) plot.getRenderer();
        renderer.setSeriesStroke(0, new BasicStroke(3.0f));
        renderer.setSeriesPaint(0, Color.MAGENTA);
        renderer.setSeriesShapesVisible(0, true);
        renderer.setSeriesShapesFilled(0, true);

        new File("output/charts").mkdirs();
        ChartUtils.saveChartAsPNG(new File("output/charts/trip_duration_line_chart.png"), chart, 800, 600);
        System.out.println("[Charts] Line chart saved.");
    }
}
