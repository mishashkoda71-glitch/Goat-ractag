package com.goatractag.app;

interface IGoatShellService {
    String setDisplaySize(int width, int height);
    String resetDisplaySize();
    String restoreDisplaySize(boolean hadOverride, int width, int height);
    String getDisplaySize();
    void destroy() = 16777114;
}
