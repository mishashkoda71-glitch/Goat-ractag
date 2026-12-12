package com.goatractag.app;

interface IGoatShellService {
    String setDisplaySize(int width, int height) = 1;
    String resetDisplaySize() = 2;
    String restoreDisplaySize(boolean hadOverride, int width, int height) = 3;
    String getDisplaySize() = 4;
    void destroy() = 16777114;
}
