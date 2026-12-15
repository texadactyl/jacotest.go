package main

import (
	"errors"
	"os"
	"os/exec"
	"path/filepath"
	"regexp"
	"runtime"
	"runtime/debug"
	"strings"
	"testing"
	"time"
)

func saveAndRestoreGlobal(t *testing.T) {
	t.Helper()
	orig := global
	t.Cleanup(func() {
		global = orig
	})
}

func setupGlobalsWorkspace(t *testing.T, versionContent string) string {
	t.Helper()
	tmpDir := t.TempDir()

	if err := os.WriteFile(filepath.Join(tmpDir, "VERSION.cfg"), []byte(versionContent), 0o644); err != nil {
		t.Fatalf("failed to write VERSION.cfg: %v", err)
	}
	if err := os.MkdirAll(filepath.Join(tmpDir, "tests", "HELPERS"), 0o755); err != nil {
		t.Fatalf("failed to create tests/HELPERS: %v", err)
	}

	return tmpDir
}

func TestGlobalsConstants(t *testing.T) {
	if RC_NORMAL != 0 {
		t.Errorf("RC_NORMAL = %d, want 0", RC_NORMAL)
	}
	if RC_COMP_ERROR != 1 {
		t.Errorf("RC_COMP_ERROR = %d, want 1", RC_COMP_ERROR)
	}
	if RC_EXEC_ERROR != 2 {
		t.Errorf("RC_EXEC_ERROR = %d, want 2", RC_EXEC_ERROR)
	}
	if RC_EXEC_TIMEOUT != 3 {
		t.Errorf("RC_EXEC_TIMEOUT = %d, want 3", RC_EXEC_TIMEOUT)
	}

	if PATH_DIR_REPORTS != "./reports" {
		t.Errorf("PATH_DIR_REPORTS = %q, want %q", PATH_DIR_REPORTS, "./reports")
	}
	if TEMPLATE_RUN_REPORT != "./reports/RUN_REPORT_%s_%s.md" {
		t.Errorf("TEMPLATE_RUN_REPORT = %q, want %q", TEMPLATE_RUN_REPORT, "./reports/RUN_REPORT_%s_%s.md")
	}
	if TEMPLATE_SUMMARY_REPORT != "./reports/Summary_%s_%s.txt" {
		t.Errorf("TEMPLATE_SUMMARY_REPORT = %q, want %q", TEMPLATE_SUMMARY_REPORT, "./reports/Summary_%s_%s.txt")
	}
	if PATH_DIR_LOGS != "./logs" {
		t.Errorf("PATH_DIR_LOGS = %q, want %q", PATH_DIR_LOGS, "./logs")
	}
	if PATH_DIR_TESTS != "./tests" {
		t.Errorf("PATH_DIR_TESTS = %q, want %q", PATH_DIR_TESTS, "./tests")
	}
	if PATH_DIR_HELPERS != "./tests/HELPERS" {
		t.Errorf("PATH_DIR_HELPERS = %q, want %q", PATH_DIR_HELPERS, "./tests/HELPERS")
	}
	if PATH_VERSION != "./VERSION.cfg" {
		t.Errorf("PATH_VERSION = %q, want %q", PATH_VERSION, "./VERSION.cfg")
	}
	if PATH_ERROR_CATEGORIES != "./ERROR_CATEGORIES.cfg" {
		t.Errorf("PATH_ERROR_CATEGORIES = %q, want %q", PATH_ERROR_CATEGORIES, "./ERROR_CATEGORIES.cfg")
	}
}

func TestGetGlobalRef(t *testing.T) {
	saveAndRestoreGlobal(t)

	ref1 := GetGlobalRef()
	ref2 := GetGlobalRef()

	if ref1 == nil {
		t.Fatal("GetGlobalRef() returned nil")
	}
	if ref1 != &global {
		t.Errorf("GetGlobalRef() = %p, want &global (%p)", ref1, &global)
	}
	if ref1 != ref2 {
		t.Errorf("GetGlobalRef() returned different pointers: %p vs %p", ref1, ref2)
	}

	ref1.Version = "v1.2.3-test"
	if global.Version != "v1.2.3-test" {
		t.Errorf("mutation via GetGlobalRef() not reflected in global: got %q, want %q", global.Version, "v1.2.3-test")
	}
}

func TestCkPathValidDirectory(t *testing.T) {
	tmpDir := t.TempDir()
	subDir := filepath.Join(tmpDir, "subdir")
	if err := os.Mkdir(subDir, 0o755); err != nil {
		t.Fatalf("os.Mkdir failed: %v", err)
	}

	// Absolute path
	gotAbs := ckPath(subDir)
	wantAbs, err := filepath.Abs(subDir)
	if err != nil {
		t.Fatalf("filepath.Abs failed: %v", err)
	}
	if gotAbs != wantAbs {
		t.Errorf("ckPath(%q) = %q, want %q", subDir, gotAbs, wantAbs)
	}

	// Relative path
	t.Chdir(tmpDir)
	gotRel := ckPath("./subdir")
	if gotRel != wantAbs {
		t.Errorf("ckPath(%q) = %q, want %q", "./subdir", gotRel, wantAbs)
	}
}

func TestInitGlobalsOpenJDK(t *testing.T) {
	saveAndRestoreGlobal(t)
	tmpDir := setupGlobalsWorkspace(t, "  v6.4.7  \n")
	t.Chdir(tmpDir)

	// Pre-set flags to true to ensure InitGlobals resets them to false
	global.FlagVerbose = true
	global.FlagCompile = true
	global.FlagExecute = true
	global.FlagMdReport = true

	ref := InitGlobals("openjdk", "java", 45, "-Xmx512m")
	if ref != &global {
		t.Fatalf("InitGlobals returned %p, want &global (%p)", ref, &global)
	}

	if ref.Version != "v6.4.7" {
		t.Errorf("Version = %q, want %q", ref.Version, "v6.4.7")
	}
	if ref.DirTests != filepath.Join(tmpDir, "tests") {
		t.Errorf("DirTests = %q, want %q", ref.DirTests, filepath.Join(tmpDir, "tests"))
	}
	if ref.DirHelpers != filepath.Join(tmpDir, "tests", "HELPERS") {
		t.Errorf("DirHelpers = %q, want %q", ref.DirHelpers, filepath.Join(tmpDir, "tests", "HELPERS"))
	}
	if ref.DirLogs != filepath.Join(tmpDir, "logs") {
		t.Errorf("DirLogs = %q, want %q", ref.DirLogs, filepath.Join(tmpDir, "logs"))
	}
	if ref.DirReports != filepath.Join(tmpDir, "reports") {
		t.Errorf("DirReports = %q, want %q", ref.DirReports, filepath.Join(tmpDir, "reports"))
	}
	if ref.LogFileExt != ".log" {
		t.Errorf("LogFileExt = %q, want %q", ref.LogFileExt, ".log")
	}

	// Verify logs and reports directories were created
	if info, err := os.Stat(ref.DirLogs); err != nil || !info.IsDir() {
		t.Errorf("expected DirLogs %q to exist as directory, err=%v", ref.DirLogs, err)
	}
	if info, err := os.Stat(ref.DirReports); err != nil || !info.IsDir() {
		t.Errorf("expected DirReports %q to exist as directory, err=%v", ref.DirReports, err)
	}

	// Verify report and summary file paths follow timestamp + jvmName templates
	reportPattern := `^` + regexp.QuoteMeta(ref.DirReports+string(os.PathSeparator)) + `RUN_REPORT_\d{4}-\d{2}-\d{2}_\d{2}\.\d{2}\.\d{2}_openjdk\.md$`
	if matched, err := regexp.MatchString(reportPattern, ref.ReportFilePath); err != nil || !matched {
		t.Errorf("ReportFilePath = %q, did not match pattern %q (err=%v)", ref.ReportFilePath, reportPattern, err)
	}

	summaryPattern := `^` + regexp.QuoteMeta(ref.DirReports+string(os.PathSeparator)) + `Summary_\d{4}-\d{2}-\d{2}_\d{2}\.\d{2}\.\d{2}_openjdk\.txt$`
	if matched, err := regexp.MatchString(summaryPattern, ref.SumFilePath); err != nil || !matched {
		t.Errorf("SumFilePath = %q, did not match pattern %q (err=%v)", ref.SumFilePath, summaryPattern, err)
	}

	wantPassFail := filepath.Join(ref.DirLogs, "passfail.txt")
	if ref.PassFailFilePath != wantPassFail {
		t.Errorf("PassFailFilePath = %q, want %q", ref.PassFailFilePath, wantPassFail)
	}

	wantErrCat := filepath.Join(tmpDir, "ERROR_CATEGORIES.cfg")
	if ref.ErrCatFilePath != wantErrCat {
		t.Errorf("ErrCatFilePath = %q, want %q", ref.ErrCatFilePath, wantErrCat)
	}

	if ref.JvmName != "openjdk" {
		t.Errorf("JvmName = %q, want %q", ref.JvmName, "openjdk")
	}
	if ref.JvmExe != "java" {
		t.Errorf("JvmExe = %q, want %q", ref.JvmExe, "java")
	}
	if ref.Deadline != 45*time.Second {
		t.Errorf("Deadline = %v, want %v", ref.Deadline, 45*time.Second)
	}
	if ref.UserXopts != "-Xmx512m" {
		t.Errorf("UserXopts = %q, want %q", ref.UserXopts, "-Xmx512m")
	}
	if ref.JavacOptPrefix != "-Xlint:all -Werror" {
		t.Errorf("JavacOptPrefix = %q, want %q", ref.JavacOptPrefix, "-Xlint:all -Werror")
	}
	if ref.JvmOptPrefix != "-ea -server" {
		t.Errorf("JvmOptPrefix = %q, want %q", ref.JvmOptPrefix, "-ea -server")
	}

	// All boolean flags should be initialized to false
	flags := map[string]bool{
		"FlagVerbose":          ref.FlagVerbose,
		"FlagCompile":          ref.FlagCompile,
		"FlagDeleteObsolete":   ref.FlagDeleteObsolete,
		"FlagMdReport":         ref.FlagMdReport,
		"FlagTwoMostRecent":    ref.FlagTwoMostRecent,
		"FlagFailedPassed":     ref.FlagFailedPassed,
		"FlagPrintMostRecent":  ref.FlagPrintMostRecent,
		"FlagClassChecksum":    ref.FlagClassChecksum,
		"FlagExecute":          ref.FlagExecute,
		"FlagDeleteMostRecent": ref.FlagDeleteMostRecent,
		"FlagReportOrphans":    ref.FlagReportOrphans,
	}
	for name, val := range flags {
		if val {
			t.Errorf("%s = true, want false", name)
		}
	}
}

func TestInitGlobalsNonJavaJvm(t *testing.T) {
	saveAndRestoreGlobal(t)
	tmpDir := setupGlobalsWorkspace(t, "v7.0.0\n")
	t.Chdir(tmpDir)

	ref := InitGlobals("jacobin", "jacobin", 120, "")
	if ref.Version != "v7.0.0" {
		t.Errorf("Version = %q, want %q", ref.Version, "v7.0.0")
	}
	if ref.JvmName != "jacobin" {
		t.Errorf("JvmName = %q, want %q", ref.JvmName, "jacobin")
	}
	if ref.JvmExe != "jacobin" {
		t.Errorf("JvmExe = %q, want %q", ref.JvmExe, "jacobin")
	}
	if ref.JvmOptPrefix != "-ea" {
		t.Errorf("JvmOptPrefix = %q, want %q", ref.JvmOptPrefix, "-ea")
	}
	if ref.Deadline != 120*time.Second {
		t.Errorf("Deadline = %v, want %v", ref.Deadline, 120*time.Second)
	}
	if ref.UserXopts != "" {
		t.Errorf("UserXopts = %q, want empty string", ref.UserXopts)
	}
	if !strings.HasSuffix(ref.ReportFilePath, "_jacobin.md") {
		t.Errorf("ReportFilePath = %q, expected suffix _jacobin.md", ref.ReportFilePath)
	}
	if !strings.HasSuffix(ref.SumFilePath, "_jacobin.txt") {
		t.Errorf("SumFilePath = %q, expected suffix _jacobin.txt", ref.SumFilePath)
	}
}

func TestGlobalsProcessHelper(t *testing.T) {
	switch os.Getenv("TEST_GLOBALS_CRASHER") {
	case "ckPath_notExist":
		ckPath(os.Getenv("TEST_GLOBALS_TARGET"))
	case "ckPath_notDir":
		ckPath(os.Getenv("TEST_GLOBALS_TARGET"))
	case "initGlobals_missingVersion":
		InitGlobals("openjdk", "java", 30, "")
	case "initGlobals_missingTests":
		InitGlobals("openjdk", "java", 30, "")
	case "initGlobals_missingHelpers":
		InitGlobals("openjdk", "java", 30, "")
	default:
		return
	}
}

func TestCkPathNonExistent(t *testing.T) {
	missingPath := filepath.Join(t.TempDir(), "does_not_exist")

	cmd := exec.Command(os.Args[0], "-test.run=TestGlobalsProcessHelper")
	cmd.Env = append(os.Environ(), "TEST_GLOBALS_CRASHER=ckPath_notExist", "TEST_GLOBALS_TARGET="+missingPath)
	out, err := cmd.CombinedOutput()

	exitErr, ok := errors.AsType[*exec.ExitError](err)
	if !ok || exitErr.ExitCode() != 1 {
		t.Fatalf("expected exit code 1, got error: %v, output: %s", err, string(out))
	}

	outStr := string(out)
	if !strings.Contains(outStr, "*** FATAL :: ") {
		t.Errorf("expected fatal prefix in output, got: %q", outStr)
	}
	if !strings.Contains(outStr, "InitGlobals:ckPath: Cannot find path") {
		t.Errorf("expected cannot find path message, got: %q", outStr)
	}
}

func TestCkPathFileNotDirectory(t *testing.T) {
	tmpDir := t.TempDir()
	filePath := filepath.Join(tmpDir, "not_a_dir.txt")
	if err := os.WriteFile(filePath, []byte("content"), 0o644); err != nil {
		t.Fatalf("os.WriteFile failed: %v", err)
	}

	cmd := exec.Command(os.Args[0], "-test.run=TestGlobalsProcessHelper")
	cmd.Env = append(os.Environ(), "TEST_GLOBALS_CRASHER=ckPath_notDir", "TEST_GLOBALS_TARGET="+filePath)
	out, err := cmd.CombinedOutput()

	exitErr, ok := errors.AsType[*exec.ExitError](err)
	if !ok || exitErr.ExitCode() != 1 {
		t.Fatalf("expected exit code 1, got error: %v, output: %s", err, string(out))
	}

	outStr := string(out)
	if !strings.Contains(outStr, "*** FATAL :: ") {
		t.Errorf("expected fatal prefix in output, got: %q", outStr)
	}
	if !strings.Contains(outStr, "exists but is not a directory") {
		t.Errorf("expected not a directory message, got: %q", outStr)
	}
}

func TestInitGlobalsMissingVersionFile(t *testing.T) {
	tmpDir := t.TempDir()

	cmd := exec.Command(os.Args[0], "-test.run=TestGlobalsProcessHelper")
	cmd.Dir = tmpDir
	cmd.Env = append(os.Environ(), "TEST_GLOBALS_CRASHER=initGlobals_missingVersion")
	out, err := cmd.CombinedOutput()

	exitErr, ok := errors.AsType[*exec.ExitError](err)
	if !ok || exitErr.ExitCode() != 1 {
		t.Fatalf("expected exit code 1, got error: %v, output: %s", err, string(out))
	}

	outStr := string(out)
	if !strings.Contains(outStr, "InitGlobals: ReadFile(./VERSION.cfg) failed") {
		t.Errorf("expected ReadFile failure message, got: %q", outStr)
	}
}

func TestInitGlobalsMissingTestsDir(t *testing.T) {
	tmpDir := t.TempDir()
	if err := os.WriteFile(filepath.Join(tmpDir, "VERSION.cfg"), []byte("v1.0.0\n"), 0o644); err != nil {
		t.Fatalf("os.WriteFile failed: %v", err)
	}

	cmd := exec.Command(os.Args[0], "-test.run=TestGlobalsProcessHelper")
	cmd.Dir = tmpDir
	cmd.Env = append(os.Environ(), "TEST_GLOBALS_CRASHER=initGlobals_missingTests")
	out, err := cmd.CombinedOutput()

	exitErr, ok := errors.AsType[*exec.ExitError](err)
	if !ok || exitErr.ExitCode() != 1 {
		t.Fatalf("expected exit code 1, got error: %v, output: %s", err, string(out))
	}

	outStr := string(out)
	if !strings.Contains(outStr, "InitGlobals:ckPath: Cannot find path") {
		t.Errorf("expected missing tests path message, got: %q", outStr)
	}
}

func TestInitGlobalsMissingHelpersDir(t *testing.T) {
	tmpDir := t.TempDir()
	if err := os.WriteFile(filepath.Join(tmpDir, "VERSION.cfg"), []byte("v1.0.0\n"), 0o644); err != nil {
		t.Fatalf("os.WriteFile failed: %v", err)
	}
	if err := os.Mkdir(filepath.Join(tmpDir, "tests"), 0o755); err != nil {
		t.Fatalf("os.Mkdir failed: %v", err)
	}

	cmd := exec.Command(os.Args[0], "-test.run=TestGlobalsProcessHelper")
	cmd.Dir = tmpDir
	cmd.Env = append(os.Environ(), "TEST_GLOBALS_CRASHER=initGlobals_missingHelpers")
	out, err := cmd.CombinedOutput()

	exitErr, ok := errors.AsType[*exec.ExitError](err)
	if !ok || exitErr.ExitCode() != 1 {
		t.Fatalf("expected exit code 1, got error: %v, output: %s", err, string(out))
	}

	outStr := string(out)
	if !strings.Contains(outStr, "InitGlobals:ckPath: Cannot find path") {
		t.Errorf("expected missing HELPERS path message, got: %q", outStr)
	}
}

func TestShowExecInfo(t *testing.T) {
	saveAndRestoreGlobal(t)
	global.Version = "v6.4.7-test"

	out := captureOutput(t, func() {
		ShowExecInfo("jacotest")
	})

	wantVersionLine := "jacotest version: v6.4.7-test\n"
	if !strings.Contains(out, wantVersionLine) {
		t.Errorf("expected output to contain %q, got: %q", wantVersionLine, out)
	}

	wantRuntimeLine := "Built with: " + runtime.Version() + "\n"
	if !strings.Contains(out, wantRuntimeLine) {
		t.Errorf("expected output to contain %q, got: %q", wantRuntimeLine, out)
	}

	// Verify any vcs.* build settings present in this binary are printed as expected
	if info, ok := debug.ReadBuildInfo(); ok {
		for _, setting := range info.Settings {
			if strings.HasPrefix(setting.Key, "vcs.") {
				val := setting.Value
				if setting.Key == "vcs.time" {
					val = UTCTimeStr2LocalTimeStr(val)
				}
				wantLine := "BuildData " + setting.Key + ": " + val + "\n"
				if !strings.Contains(out, wantLine) {
					t.Errorf("expected output to contain %q, got: %q", wantLine, out)
				}
			}
		}
	}
}
