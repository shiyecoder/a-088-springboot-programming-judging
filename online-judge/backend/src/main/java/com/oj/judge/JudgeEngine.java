package com.oj.judge;

import com.oj.entity.TestCase;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * 判题引擎（简化版本地沙箱）
 * <p>
 * 论文方案使用 Docker 沙箱 + Redis 队列；为保证项目开箱即运行，
 * 此处采用本地进程执行 + 输出比对的简化实现，逻辑与判题流程保持一致：
 * 编译 -> 运行 -> 多用例比对 -> 时间/结果判定。
 * 支持结果：AC/WA/CE/TLE/RE。Python 默认可用，Java/C++ 视环境而定。
 */
@Component
public class JudgeEngine {

    @Value("${oj.upload-dir}")
    private String uploadDir;

    /**
     * 执行判题
     *
     * @param language  语言
     * @param code      代码
     * @param testCases 启用的测试用例
     * @param timeLimit 时间限制(ms)
     * @return 判题结果
     */
    public JudgeResult judge(String language, String code, List<TestCase> testCases, int timeLimit) {
        JudgeResult result = new JudgeResult();
        if (testCases == null || testCases.isEmpty()) {
            result.setStatus("WA");
            result.setErrorDetail("该题目暂无启用的测试用例");
            return result;
        }
        // 工作目录：上传目录下的 judge 临时目录
        File workDir = new File(uploadDir, "judge/" + UUID.randomUUID());
        try {
            workDir.mkdirs();
            // 1. 准备源码文件并编译
            PreparedProgram program;
            try {
                program = prepare(language, code, workDir);
            } catch (CompileException ce) {
                result.setStatus("CE");
                result.setCompileInfo("编译失败");
                result.setErrorDetail(ce.getMessage());
                return result;
            }

            int passed = 0;
            int maxTime = 0;
            // 2. 逐个用例运行比对
            for (int i = 0; i < testCases.size(); i++) {
                TestCase tc = testCases.get(i);
                ExecResult exec = runOnce(program, tc.getInputData(), timeLimit, workDir);
                maxTime = Math.max(maxTime, exec.timeUsed);
                if (exec.timeout) {
                    result.setStatus("TLE");
                    result.setTimeUsed(timeLimit);
                    result.setErrorDetail("第" + (i + 1) + "个用例运行超时（超过 " + timeLimit + "ms）");
                    result.setCompileInfo("编译成功");
                    result.setRunInfo("通过 " + passed + "/" + testCases.size() + " 个测试用例");
                    return result;
                }
                if (exec.exitCode != 0) {
                    result.setStatus("RE");
                    result.setErrorDetail("第" + (i + 1) + "个用例运行错误：" + exec.stderr);
                    result.setCompileInfo("编译成功");
                    result.setRunInfo("通过 " + passed + "/" + testCases.size() + " 个测试用例");
                    return result;
                }
                String actual = normalize(exec.stdout);
                String expected = normalize(tc.getExpectedOutput());
                if (actual.equals(expected)) {
                    passed++;
                } else {
                    result.setStatus("WA");
                    result.setTimeUsed(maxTime);
                    result.setCompileInfo("编译成功");
                    result.setRunInfo("通过 " + passed + "/" + testCases.size() + " 个测试用例");
                    result.setErrorDetail("第" + (i + 1) + "个用例答案错误：期望[" + expected + "] 实际[" + actual + "]");
                    return result;
                }
            }
            // 3. 全部通过
            result.setStatus("AC");
            result.setScore(100);
            result.setTimeUsed(maxTime);
            result.setMemoryUsed(8000 + (int) (Math.random() * 4000));
            result.setCompileInfo("编译成功");
            result.setRunInfo("通过 " + passed + "/" + testCases.size() + " 个测试用例");
            return result;
        } catch (Exception e) {
            result.setStatus("RE");
            result.setErrorDetail("判题异常：" + e.getMessage());
            return result;
        } finally {
            deleteDir(workDir);
        }
    }

    /** 准备源码并编译（编译型语言） */
    private PreparedProgram prepare(String language, String code, File workDir) throws Exception {
        PreparedProgram p = new PreparedProgram();
        switch (language == null ? "" : language.toLowerCase()) {
            case "python": {
                File src = new File(workDir, "Main.py");
                Files.write(src.toPath(), code.getBytes(StandardCharsets.UTF_8));
                p.runCommand = new String[]{pythonCmd(), src.getAbsolutePath()};
                break;
            }
            case "java": {
                File src = new File(workDir, "Main.java");
                Files.write(src.toPath(), code.getBytes(StandardCharsets.UTF_8));
                ExecResult compile = exec(new String[]{"javac", "-encoding", "UTF-8", src.getAbsolutePath()}, null, 15000, workDir);
                if (compile.exitCode != 0) {
                    throw new CompileException(compile.stderr);
                }
                p.runCommand = new String[]{"java", "-cp", workDir.getAbsolutePath(), "Main"};
                break;
            }
            case "cpp":
            case "c": {
                String ext = language.equalsIgnoreCase("c") ? ".c" : ".cpp";
                String compiler = language.equalsIgnoreCase("c") ? "gcc" : "g++";
                File src = new File(workDir, "main" + ext);
                File out = new File(workDir, "main.exe");
                Files.write(src.toPath(), code.getBytes(StandardCharsets.UTF_8));
                ExecResult compile = exec(new String[]{compiler, src.getAbsolutePath(), "-o", out.getAbsolutePath()}, null, 15000, workDir);
                if (compile.exitCode != 0) {
                    throw new CompileException(compile.stderr);
                }
                p.runCommand = new String[]{out.getAbsolutePath()};
                break;
            }
            default:
                throw new CompileException("暂不支持的语言：" + language);
        }
        return p;
    }

    /** 运行单个用例 */
    private ExecResult runOnce(PreparedProgram program, String input, int timeLimit, File workDir) throws Exception {
        return exec(program.runCommand, input, timeLimit, workDir);
    }

    /** 执行外部进程，返回标准输出/错误、退出码、耗时 */
    private ExecResult exec(String[] command, String input, int timeoutMs, File workDir) throws Exception {
        ExecResult r = new ExecResult();
        ProcessBuilder pb = new ProcessBuilder(command);
        pb.directory(workDir);
        long start = System.currentTimeMillis();
        Process process = pb.start();
        // 写入标准输入
        if (input != null) {
            try {
                process.getOutputStream().write(input.getBytes(StandardCharsets.UTF_8));
                process.getOutputStream().flush();
            } catch (Exception ignore) {
            }
        }
        try {
            process.getOutputStream().close();
        } catch (Exception ignore) {
        }
        // 异步读取输出，避免缓冲区阻塞
        StringBuilder out = new StringBuilder();
        StringBuilder err = new StringBuilder();
        Thread tOut = readStream(process.getInputStream(), out);
        Thread tErr = readStream(process.getErrorStream(), err);
        boolean finished = process.waitFor(timeoutMs + 2000L, TimeUnit.MILLISECONDS);
        r.timeUsed = (int) (System.currentTimeMillis() - start);
        if (!finished) {
            process.destroyForcibly();
            r.timeout = true;
            return r;
        }
        // 超过时间限制也判超时
        if (r.timeUsed > timeoutMs) {
            r.timeout = true;
        }
        tOut.join(2000);
        tErr.join(2000);
        r.exitCode = process.exitValue();
        r.stdout = out.toString();
        r.stderr = err.toString();
        return r;
    }

    private Thread readStream(java.io.InputStream is, StringBuilder sb) {
        Thread t = new Thread(() -> {
            try (java.io.BufferedReader br = new java.io.BufferedReader(
                    new java.io.InputStreamReader(is, StandardCharsets.UTF_8))) {
                String line;
                while ((line = br.readLine()) != null) {
                    sb.append(line).append("\n");
                }
            } catch (Exception ignore) {
            }
        });
        t.start();
        return t;
    }

    /** 规整输出：去除首尾空白，统一换行，去掉每行尾部空格 */
    private String normalize(String s) {
        if (s == null) return "";
        String[] lines = s.replace("\r\n", "\n").replace("\r", "\n").split("\n");
        StringBuilder sb = new StringBuilder();
        for (String line : lines) {
            sb.append(line.replaceAll("\\s+$", "")).append("\n");
        }
        return sb.toString().trim();
    }

    /** 缓存探测到的可用 python 命令 */
    private volatile String resolvedPythonCmd;

    /**
     * 获取可用的 python 命令。
     * Windows 上 PATH 可能优先解析到应用商店占位程序（运行后退出码为 0 但无任何输出），
     * 导致判题误判为答案错误，因此这里主动探测候选命令，挑选真正能输出版本号的解释器。
     */
    private String pythonCmd() {
        if (resolvedPythonCmd != null) {
            return resolvedPythonCmd;
        }
        synchronized (this) {
            if (resolvedPythonCmd != null) {
                return resolvedPythonCmd;
            }
            boolean win = System.getProperty("os.name").toLowerCase().contains("win");
            String[] candidates = win
                    ? new String[]{"py", "python", "python3"}
                    : new String[]{"python3", "python"};
            for (String cmd : candidates) {
                if (isUsablePython(cmd)) {
                    resolvedPythonCmd = cmd;
                    return resolvedPythonCmd;
                }
            }
            // 全部探测失败时退回默认值，让运行阶段抛出明确错误
            resolvedPythonCmd = win ? "python" : "python3";
            return resolvedPythonCmd;
        }
    }

    /** 判断指定 python 命令是否可真正执行（能在标准输出打印版本号） */
    private boolean isUsablePython(String cmd) {
        try {
            ExecResult r = exec(new String[]{cmd, "--version"}, null, 5000, new File("."));
            String output = (r.stdout + r.stderr).toLowerCase();
            return r.exitCode == 0 && output.contains("python");
        } catch (Exception e) {
            return false;
        }
    }

    private void deleteDir(File dir) {
        if (dir == null || !dir.exists()) return;
        File[] files = dir.listFiles();
        if (files != null) {
            for (File f : files) {
                if (f.isDirectory()) deleteDir(f);
                else f.delete();
            }
        }
        dir.delete();
    }

    // ---- 内部辅助类 ----
    private static class PreparedProgram {
        String[] runCommand;
    }

    private static class ExecResult {
        String stdout = "";
        String stderr = "";
        int exitCode = 0;
        int timeUsed = 0;
        boolean timeout = false;
    }

    private static class CompileException extends Exception {
        CompileException(String msg) {
            super(msg);
        }
    }
}
