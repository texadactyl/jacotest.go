package main

import (
	"os"
	"path/filepath"
	"strings"
	"testing"
)

func createTestCaseDir(t *testing.T, baseDir, name string) {
	t.Helper()
	dir := filepath.Join(baseDir, name)
	if err := os.MkdirAll(dir, 0o755); err != nil {
		t.Fatalf("failed to create dir %s: %v", dir, err)
	}
	content := "/*Jacotest-Catalogue\nName: " + name + "\nDesc: Description for " + name + "\nKeywords: test\n*/\npublic class main {}\n"
	if err := os.WriteFile(filepath.Join(dir, "main.java"), []byte(content), 0o644); err != nil {
		t.Fatalf("failed to write main.java for %s: %v", name, err)
	}
}

func TestSortDirEntriesCaseInsensitive(t *testing.T) {
	tmpDir := t.TempDir()
	names := []string{"JACOBIN-0161", "abstract-1", "HELPERS", "beta-1", "jacobin-0160"}
	for _, name := range names {
		if err := os.Mkdir(filepath.Join(tmpDir, name), 0o755); err != nil {
			t.Fatalf("mkdir %s: %v", name, err)
		}
	}

	dirEntries, err := os.ReadDir(tmpDir)
	if err != nil {
		t.Fatalf("ReadDir failed: %v", err)
	}

	sortDirEntries(&dirEntries)

	want := []string{"abstract-1", "beta-1", "HELPERS", "jacobin-0160", "JACOBIN-0161"}
	if len(dirEntries) != len(want) {
		t.Fatalf("got %d entries, want %d", len(dirEntries), len(want))
	}
	for i, w := range want {
		if dirEntries[i].Name() != w {
			t.Errorf("entry[%d] = %q, want %q", i, dirEntries[i].Name(), w)
		}
	}
}

func TestGencatPreservesCaseInsensitiveOrder(t *testing.T) {
	tmpDir := t.TempDir()
	names := []string{"JACOBIN-0161", "abstract-1", "HELPERS", "beta-1", "jacobin-0160"}
	for _, name := range names {
		createTestCaseDir(t, tmpDir, name)
	}

	outPath := filepath.Join(tmpDir, "TEST_CASE_CATALOGUE.md")

	origTestsDir := testsDir
	origOutFilePath := outFilePath
	t.Cleanup(func() {
		testsDir = origTestsDir
		outFilePath = origOutFilePath
	})

	testsDir = tmpDir
	outFilePath = outPath

	gencat()

	data, err := os.ReadFile(outPath)
	if err != nil {
		t.Fatalf("failed to read generated catalogue: %v", err)
	}

	wantOrder := []string{"abstract-1", "beta-1", "HELPERS", "jacobin-0160", "JACOBIN-0161"}
	var gotOrder []string
	for _, line := range strings.Split(string(data), "\n") {
		if strings.HasPrefix(line, "| `") {
			rest := strings.TrimPrefix(line, "| `")
			if name, _, ok := strings.Cut(rest, "`"); ok {
				gotOrder = append(gotOrder, name)
			}
		}
	}

	if len(gotOrder) != len(wantOrder) {
		t.Fatalf("got %d catalogue rows (%v), want %d (%v)", len(gotOrder), gotOrder, len(wantOrder), wantOrder)
	}
	for i, w := range wantOrder {
		if gotOrder[i] != w {
			t.Errorf("row[%d] = %q, want %q (full order: %v)", i, gotOrder[i], w, gotOrder)
		}
	}
}
