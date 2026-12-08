package main

import (
	"image/color"
	"log"
	"math"
	"os"
	"time"

	"gonum.org/v1/plot"
	"gonum.org/v1/plot/plotter"
	"gonum.org/v1/plot/vg"
	"gonum.org/v1/plot/vg/draw"
	"gonum.org/v1/plot/vg/vgimg"
)

// VariableConfig pairs our metrics with their metadata for clean looping
type VariableConfig struct {
	Name   string
	Color  color.RGBA
	Values []float64
}

func plodder(testCaseName string, dataSamples []PerfDataRow) {
	dirPlots := "plots"
	err := os.MkdirAll(dirPlots, 0755)
	if err != nil {
		fatalErr(err, "os.MkdirAll(%s, 0755) failed", dirPlots)
	}
	pngPath := dirPlots + string(os.PathSeparator) + testCaseName + ".png"
	plt := plot.New()
	ndates := len(dataSamples)

	plt.Title.Text = "Historical Performance"
	plt.X.Label.Text = "Dates"
	plt.Y.Label.Text = "E.T. (sec)"

	// Define 2 dependent variables with distinct colors
	variables := []VariableConfig{
		{
			Name:   "E.T. (sec)",
			Color:  color.RGBA{R: 0, G: 122, B: 255, A: 255}, // Electric Blue
			Values: []float64{},
		},
		/*{
			Name:   "Heap (MB)",
			Color:  color.RGBA{R: 40, G: 167, B: 69, A: 255}, // Forest Green
			Values: []float64{},
		},*/
	}

	// Set time stamps, the independent variable.
	timestamps := make([]float64, ndates)
	for ix := range ndates {
		startTime, err := time.Parse("2006-01-02", dataSamples[ix].DateUTC)
		if err != nil {
			fatalErr(err, "time.Parse(%s) failed", dataSamples[ix].DateUTC)
		}
		timestamps[ix] = float64(startTime.Unix())
	}

	// Standalone legend, drawn only in the external legend area.
	// plt.Legend stays empty, so plt.Draw() paints no legend inside the plot.
	extLegend := plot.NewLegend()
	extLegend.TextStyle = plt.Legend.TextStyle // keep the plot's default text styling

	// Loop through your configuration slice to build and inject the lines
	for jx, v := range variables {
		pts := make(plotter.XYs, ndates)
		for ix := range ndates {
			switch jx {
			case 0:
				v.Values = append(v.Values, dataSamples[ix].ElapsedMsecs/1000.0)
			case 1:
				v.Values = append(v.Values, float64(dataSamples[ix].AllocatedMb))
			}
			pts[ix] = plotter.XY{
				X: timestamps[ix],
				Y: v.Values[ix],
			}
		}

		line, err := plotter.NewLine(pts)
		if err != nil {
			log.Panic(err)
		}
		line.Color = v.Color
		line.Width = vg.Points(2)

		// Add the line to the plot, and its entry to the external legend only
		plt.Add(line)
		extLegend.Add(v.Name, line)
	}

	// Clean formatting to ensure labels are not cut off on bottom or left side
	plt.X.Tick.Marker = plot.TimeTicks{
		Format: "2006-01-02",
	}

	plt.X.Tick.Label.Rotation = math.Pi / 4
	plt.X.Tick.Label.XAlign = draw.XRight
	plt.X.Tick.Label.YAlign = draw.YCenter

	plt.X.Padding = vg.Points(55) // Keeps the tail edges of dates safely inside the box
	plt.Y.Padding = vg.Points(45) // Shifts chart right so the first date text doesn't clip on the left frame

	// =========================================================================
	// PUSH LEGEND COMPLETELY OUTSIDE (Right Side Whitespace Margin)
	// =========================================================================

	// Define the overall image dimensions (Make it wide to hold both pieces)
	width := 11.5 * vg.Inch
	height := 5.5 * vg.Inch

	// Allocate space for your external legend box
	legendWidth := 2.0 * vg.Inch

	// 2. Initialize a blank image backing canvas
	canvas := vgimg.New(width, height)
	baseDrawArea := draw.New(canvas)

	// CROP THE CANVAS INTO TWO SEPARATE ROOMS:
	// Room A: The plot graphic area (Takes the full size minus the legend width on the right)
	plotArea := draw.Crop(baseDrawArea, 0, -legendWidth, 0, 0)

	// Room B: The legend destination box (Occupies just that rightmost slice)
	legendArea := draw.Crop(baseDrawArea, width-legendWidth, 0, 0, 0)

	// 4. Reset the legend anchors so they align cleanly inside Room B
	extLegend.Left = true
	extLegend.Top = true
	extLegend.XOffs = vg.Points(10) // Small margin away from the chart boundary line
	extLegend.YOffs = vg.Points(0)

	// Draw each component explicitly into its own space
	plt.Draw(plotArea)         // Paints your 4 lines and rotated axes (no legend)
	extLegend.Draw(legendArea) // Paints the legend key completely separate

	// Write the final visual canvas out to a PNG file
	err = writePNG(pngPath, canvas)
	if err != nil {
		fatalErr(err, "writePNG(%s, canvas) failed", pngPath)
	}

}

// WritePNG - write the PNG file from the canvas.
func writePNG(pngPath string, canvas *vgimg.Canvas) (err error) {
	filePNG, err := os.Create(pngPath)
	if err != nil {
		return err
	}
	defer func() {
		if errClose := filePNG.Close(); err == nil {
			err = errClose
		}
	}()

	_, err = vgimg.PngCanvas{Canvas: canvas}.WriteTo(filePNG)
	return err
}
