/*
Generate the test case catalogue.
*/

package main

import (
	"bufio"
	"bytes"
	"fmt"
	"os"
	"path/filepath"
	"slices"
	"strings"
)

var (
	testsDir    = "tests"
	outFilePath = "TEST_CASE_CATALOGUE.md"
)

type catalogueEntry struct {
	Name     string
	Desc     string
	Keywords string
}

func gencat() {
	var err error

	testsDir, err = filepath.Abs(testsDir)
	if err != nil {
		fatalErr(err, "gencat: failed to get absolute path for %s", testsDir)
	}

	outFilePath, err = filepath.Abs(outFilePath)
	if err != nil {
		fatalErr(err, "gencat: failed to get absolute path for %s", outFilePath)
	}

	entries, err := collectEntries(testsDir)
	if err != nil {
		fatalErr(err, "gencat: collectEntries(%s) failed", testsDir)
	}

	mdByteSlice := renderMarkdown(entries)
	if err := os.WriteFile(outFilePath, mdByteSlice, 0o644); err != nil {
		fatalErr(err, "gencat: failed to write %s", outFilePath)
	}

	logger("Generated %s with %d test case entries.", outFilePath, len(entries))
}

// sortDirEntries - Case-insensitive sort of directory entries.
func sortDirEntries(entry *[]os.DirEntry) {
	slices.SortFunc(*entry, func(a, b os.DirEntry) int {
		if cmp := strings.Compare(strings.ToLower(a.Name()), strings.ToLower(b.Name())); cmp != 0 {
			return cmp
		}
		return strings.Compare(a.Name(), b.Name())
	})
}

// collectEntries - Collects catalogue entries from the tests directory.
func collectEntries(testsDir string) ([]catalogueEntry, error) {
	dirEntries, err := os.ReadDir(testsDir)
	if err != nil {
		return nil, fmt.Errorf("collectEntries: reading tests directory %s: %w", testsDir, err)
	}
	sortDirEntries(&dirEntries)

	var entries []catalogueEntry
	for _, de := range dirEntries {
		if !de.IsDir() {
			continue
		}
		mainJava := filepath.Join(testsDir, de.Name(), "main.java")
		info, err := os.Stat(mainJava)
		if err != nil || info.IsDir() {
			continue
		}

		entry, err := parseCatalogueBlock(mainJava)
		if err != nil {
			return nil, fmt.Errorf("%s: %w", mainJava, err)
		}
		entries = append(entries, entry)
	}

	if len(entries) == 0 {
		return nil, fmt.Errorf("collectEntries: no test cases with Jacotest-Catalogue blocks found in %s", testsDir)
	}
	return entries, nil
}

// parseCatalogueBlock - Parses a catalogue block from a main.java file.
func parseCatalogueBlock(path string) (catalogueEntry, error) {
	file, err := os.Open(path)
	if err != nil {
		return catalogueEntry{}, err
	}
	defer file.Close()

	var (
		inBlock bool
		found   bool
		entry   catalogueEntry
	)

	scanner := bufio.NewScanner(file)
	for scanner.Scan() {
		line := strings.TrimSpace(scanner.Text())

		if !inBlock {
			if strings.HasPrefix(line, "/*Jacotest-Catalogue") {
				inBlock = true
				found = true
			}
			continue
		}

		if strings.HasPrefix(line, "*/") {
			break
		}

		if k, v, ok := strings.Cut(line, ":"); ok {
			key := strings.ToLower(strings.TrimSpace(k))
			val := strings.TrimSpace(v)
			switch key {
			case "name":
				entry.Name = val
			case "desc":
				entry.Desc = val
			case "keywords":
				entry.Keywords = val
			}
		}
	}
	if err := scanner.Err(); err != nil {
		return catalogueEntry{}, err
	}

	if !found {
		return catalogueEntry{}, fmt.Errorf("missing /*Jacotest-Catalogue block")
	}
	if entry.Name == "" || entry.Desc == "" || entry.Keywords == "" {
		return catalogueEntry{}, fmt.Errorf("incomplete Jacotest-Catalogue block (name=%q, desc=%q, keywords=%q)",
			entry.Name, entry.Desc, entry.Keywords)
	}
	return entry, nil
}

// escapeCell - Escapes a cell value for Markdown.
func escapeCell(str string) string {
	str = strings.ReplaceAll(str, "\r\n", " ")
	str = strings.ReplaceAll(str, "\n", " ")
	str = strings.ReplaceAll(str, "|", `\|`)
	return str
}

// renderMarkdown - Renders a Markdown table of catalogue entries.
func renderMarkdown(entries []catalogueEntry) []byte {
	var buf bytes.Buffer
	fmt.Fprintf(&buf, "# Jacotest Test Case Catalogue\n\n")
	fmt.Fprintf(&buf, "This file is a catalogue of Jacotest cases (%d total). Entries appear in case-insensitive order by test case name.\n\n", len(entries))
	buf.WriteString("| Name | Description | Keywords |\n")
	buf.WriteString("| :--- | :--- | :--- |\n")
	for _, entry := range entries {
		fmt.Fprintf(&buf, "| `%s` | %s | %s |\n",
			escapeCell(entry.Name),
			escapeCell(entry.Desc),
			escapeCell(entry.Keywords),
		)
	}
	return buf.Bytes()
}
