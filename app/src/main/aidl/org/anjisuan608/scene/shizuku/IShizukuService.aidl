package org.anjisuan608.scene.shizuku;

interface IShizukuService {
    void destroy();
    String execShell(String command);
    String execDetachedScript(String scriptPath);
    String inspectFile(String path);
    String deleteFile(String path);
    String writeEmptyFile(String path);
    String getPackageVersion(String packageName);
}
