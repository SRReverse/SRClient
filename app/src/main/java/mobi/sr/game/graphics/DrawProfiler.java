package mobi.sr.game.graphics;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.GL20;
import java.nio.Buffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import mobi.square.graphics.GLUtils;

/* JADX INFO: loaded from: classes3.dex */
public class DrawProfiler implements GL20 {
    private final GL20 gl20;
    private static DrawProfiler profiler;
    private static int frame = 0;
    private static int draws = 0;
    private static boolean enable = false;

    protected DrawProfiler(GL20 gl20) {
        this.gl20 = gl20;
    }

    public static boolean isEnable() {
        return enable;
    }

    public static void enable() {
        if (!isEnable()) {
            profiler = new DrawProfiler(Gdx.gl20);
            Gdx.gl20 = profiler;
            Gdx.gl = profiler;
        }
    }

    public static void disable() {
        if (isEnable()) {
            Gdx.gl20 = profiler.gl20;
            Gdx.gl = profiler.gl20;
            profiler = null;
        }
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glDrawArrays(int mode, int first, int count) throws Throwable {
        this.gl20.glDrawArrays(mode, first, count);
        drawFrame();
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glDrawElements(int mode, int count, int type, Buffer indices) throws Throwable {
        this.gl20.glDrawElements(mode, count, type, indices);
        drawFrame();
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glDrawElements(int mode, int count, int type, int indices) throws Throwable {
        this.gl20.glDrawElements(mode, count, type, indices);
        drawFrame();
    }

    public static void drawFrame() throws Throwable {
        String dirName = String.format("D:/frames/%d/", Integer.valueOf(frame));
        FileHandle dir = Gdx.files.absolute(dirName);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        GLUtils.drawFrameToFile(dirName + draws, true);
        draws++;
    }

    public static void resetFrame() {
        frame++;
        draws = 0;
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glActiveTexture(int texture) {
        this.gl20.glActiveTexture(texture);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glBindTexture(int target, int texture) {
        this.gl20.glBindTexture(target, texture);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glBlendFunc(int sfactor, int dfactor) {
        this.gl20.glBlendFunc(sfactor, dfactor);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glClear(int mask) {
        this.gl20.glClear(mask);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glClearColor(float red, float green, float blue, float alpha) {
        this.gl20.glClearColor(red, green, blue, alpha);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glClearDepthf(float depth) {
        this.gl20.glClearDepthf(depth);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glClearStencil(int s) {
        this.gl20.glClearStencil(s);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glColorMask(boolean red, boolean green, boolean blue, boolean alpha) {
        this.gl20.glColorMask(red, green, blue, alpha);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glCompressedTexImage2D(int target, int level, int internalformat, int width, int height, int border, int imageSize, Buffer data) {
        this.gl20.glCompressedTexImage2D(target, level, internalformat, width, height, border, imageSize, data);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glCompressedTexSubImage2D(int target, int level, int xoffset, int yoffset, int width, int height, int format, int imageSize, Buffer data) {
        this.gl20.glCompressedTexSubImage2D(target, level, xoffset, yoffset, width, height, format, imageSize, data);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glCopyTexImage2D(int target, int level, int internalformat, int x, int y, int width, int height, int border) {
        this.gl20.glCopyTexImage2D(target, level, internalformat, x, y, width, height, border);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glCopyTexSubImage2D(int target, int level, int xoffset, int yoffset, int x, int y, int width, int height) {
        this.gl20.glCopyTexSubImage2D(target, level, xoffset, yoffset, x, y, width, height);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glCullFace(int mode) {
        this.gl20.glCullFace(mode);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glDeleteTextures(int n, IntBuffer textures) {
        this.gl20.glDeleteTextures(n, textures);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glDeleteTexture(int texture) {
        this.gl20.glDeleteTexture(texture);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glDepthFunc(int func) {
        this.gl20.glDepthFunc(func);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glDepthMask(boolean flag) {
        this.gl20.glDepthMask(flag);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glDepthRangef(float zNear, float zFar) {
        this.gl20.glDepthRangef(zNear, zFar);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glDisable(int cap) {
        this.gl20.glDisable(cap);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glEnable(int cap) {
        this.gl20.glEnable(cap);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glFinish() {
        this.gl20.glFinish();
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glFlush() {
        this.gl20.glFlush();
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glFrontFace(int mode) {
        this.gl20.glFrontFace(mode);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glGenTextures(int n, IntBuffer textures) {
        this.gl20.glGenTextures(n, textures);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public int glGenTexture() {
        return this.gl20.glGenTexture();
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public int glGetError() {
        return this.gl20.glGetError();
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glGetIntegerv(int pname, IntBuffer params) {
        this.gl20.glGetIntegerv(pname, params);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public String glGetString(int name) {
        return this.gl20.glGetString(name);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glHint(int target, int mode) {
        this.gl20.glHint(target, mode);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glLineWidth(float width) {
        this.gl20.glLineWidth(width);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glPixelStorei(int pname, int param) {
        this.gl20.glPixelStorei(pname, param);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glPolygonOffset(float factor, float units) {
        this.gl20.glPolygonOffset(factor, units);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glReadPixels(int x, int y, int width, int height, int format, int type, Buffer pixels) {
        this.gl20.glReadPixels(x, y, width, height, format, type, pixels);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glScissor(int x, int y, int width, int height) {
        this.gl20.glScissor(x, y, width, height);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glStencilFunc(int func, int ref, int mask) {
        this.gl20.glStencilFunc(func, ref, mask);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glStencilMask(int mask) {
        this.gl20.glStencilMask(mask);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glStencilOp(int fail, int zfail, int zpass) {
        this.gl20.glStencilOp(fail, zfail, zpass);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glTexImage2D(int target, int level, int internalformat, int width, int height, int border, int format, int type, Buffer pixels) {
        this.gl20.glTexImage2D(target, level, internalformat, width, height, border, format, type, pixels);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glTexParameterf(int target, int pname, float param) {
        this.gl20.glTexParameterf(target, pname, param);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glTexSubImage2D(int target, int level, int xoffset, int yoffset, int width, int height, int format, int type, Buffer pixels) {
        this.gl20.glTexSubImage2D(target, level, xoffset, yoffset, width, height, format, type, pixels);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glViewport(int x, int y, int width, int height) {
        this.gl20.glViewport(x, y, width, height);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glAttachShader(int program, int shader) {
        this.gl20.glAttachShader(program, shader);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glBindAttribLocation(int program, int index, String name) {
        this.gl20.glBindAttribLocation(program, index, name);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glBindBuffer(int target, int buffer) {
        this.gl20.glBindBuffer(target, buffer);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glBindFramebuffer(int target, int framebuffer) {
        this.gl20.glBindFramebuffer(target, framebuffer);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glBindRenderbuffer(int target, int renderbuffer) {
        this.gl20.glBindRenderbuffer(target, renderbuffer);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glBlendColor(float red, float green, float blue, float alpha) {
        this.gl20.glBlendColor(red, green, blue, alpha);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glBlendEquation(int mode) {
        this.gl20.glBlendEquation(mode);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glBlendEquationSeparate(int modeRGB, int modeAlpha) {
        this.gl20.glBlendEquationSeparate(modeRGB, modeAlpha);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glBlendFuncSeparate(int srcRGB, int dstRGB, int srcAlpha, int dstAlpha) {
        this.gl20.glBlendFuncSeparate(srcRGB, dstRGB, srcAlpha, dstAlpha);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glBufferData(int target, int size, Buffer data, int usage) {
        this.gl20.glBufferData(target, size, data, usage);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glBufferSubData(int target, int offset, int size, Buffer data) {
        this.gl20.glBufferSubData(target, offset, size, data);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public int glCheckFramebufferStatus(int target) {
        return this.gl20.glCheckFramebufferStatus(target);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glCompileShader(int shader) {
        this.gl20.glCompileShader(shader);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public int glCreateProgram() {
        return this.gl20.glCreateProgram();
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public int glCreateShader(int type) {
        return this.gl20.glCreateShader(type);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glDeleteBuffer(int buffer) {
        this.gl20.glDeleteBuffer(buffer);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glDeleteBuffers(int n, IntBuffer buffers) {
        this.gl20.glDeleteBuffers(n, buffers);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glDeleteFramebuffer(int framebuffer) {
        this.gl20.glDeleteFramebuffer(framebuffer);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glDeleteFramebuffers(int n, IntBuffer framebuffers) {
        this.gl20.glDeleteFramebuffers(n, framebuffers);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glDeleteProgram(int program) {
        this.gl20.glDeleteProgram(program);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glDeleteRenderbuffer(int renderbuffer) {
        this.gl20.glDeleteRenderbuffer(renderbuffer);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glDeleteRenderbuffers(int n, IntBuffer renderbuffers) {
        this.gl20.glDeleteRenderbuffers(n, renderbuffers);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glDeleteShader(int shader) {
        this.gl20.glDeleteShader(shader);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glDetachShader(int program, int shader) {
        this.gl20.glDetachShader(program, shader);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glDisableVertexAttribArray(int index) {
        this.gl20.glDisableVertexAttribArray(index);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glEnableVertexAttribArray(int index) {
        this.gl20.glEnableVertexAttribArray(index);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glFramebufferRenderbuffer(int target, int attachment, int renderbuffertarget, int renderbuffer) {
        this.gl20.glFramebufferRenderbuffer(target, attachment, renderbuffertarget, renderbuffer);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glFramebufferTexture2D(int target, int attachment, int textarget, int texture, int level) {
        this.gl20.glFramebufferTexture2D(target, attachment, textarget, texture, level);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public int glGenBuffer() {
        return this.gl20.glGenBuffer();
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glGenBuffers(int n, IntBuffer buffers) {
        this.gl20.glGenBuffers(n, buffers);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glGenerateMipmap(int target) {
        this.gl20.glGenerateMipmap(target);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public int glGenFramebuffer() {
        return this.gl20.glGenFramebuffer();
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glGenFramebuffers(int n, IntBuffer framebuffers) {
        this.gl20.glGenFramebuffers(n, framebuffers);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public int glGenRenderbuffer() {
        return this.gl20.glGenRenderbuffer();
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glGenRenderbuffers(int n, IntBuffer renderbuffers) {
        this.gl20.glGenRenderbuffers(n, renderbuffers);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public String glGetActiveAttrib(int program, int index, IntBuffer size, Buffer type) {
        return this.gl20.glGetActiveAttrib(program, index, size, type);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public String glGetActiveUniform(int program, int index, IntBuffer size, Buffer type) {
        return this.gl20.glGetActiveUniform(program, index, size, type);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glGetAttachedShaders(int program, int maxcount, Buffer count, IntBuffer shaders) {
        this.gl20.glGetAttachedShaders(program, maxcount, count, shaders);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public int glGetAttribLocation(int program, String name) {
        return this.gl20.glGetAttribLocation(program, name);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glGetBooleanv(int pname, Buffer params) {
        this.gl20.glGetBooleanv(pname, params);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glGetBufferParameteriv(int target, int pname, IntBuffer params) {
        this.gl20.glGetBufferParameteriv(target, pname, params);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glGetFloatv(int pname, FloatBuffer params) {
        this.gl20.glGetFloatv(pname, params);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glGetFramebufferAttachmentParameteriv(int target, int attachment, int pname, IntBuffer params) {
        this.gl20.glGetFramebufferAttachmentParameteriv(target, attachment, pname, params);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glGetProgramiv(int program, int pname, IntBuffer params) {
        this.gl20.glGetProgramiv(program, pname, params);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public String glGetProgramInfoLog(int program) {
        return this.gl20.glGetProgramInfoLog(program);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glGetRenderbufferParameteriv(int target, int pname, IntBuffer params) {
        this.gl20.glGetRenderbufferParameteriv(target, pname, params);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glGetShaderiv(int shader, int pname, IntBuffer params) {
        this.gl20.glGetShaderiv(shader, pname, params);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public String glGetShaderInfoLog(int shader) {
        return this.gl20.glGetShaderInfoLog(shader);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glGetShaderPrecisionFormat(int shadertype, int precisiontype, IntBuffer range, IntBuffer precision) {
        this.gl20.glGetShaderPrecisionFormat(shadertype, precisiontype, range, precision);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glGetTexParameterfv(int target, int pname, FloatBuffer params) {
        this.gl20.glGetTexParameterfv(target, pname, params);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glGetTexParameteriv(int target, int pname, IntBuffer params) {
        this.gl20.glGetTexParameteriv(target, pname, params);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glGetUniformfv(int program, int location, FloatBuffer params) {
        this.gl20.glGetUniformfv(program, location, params);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glGetUniformiv(int program, int location, IntBuffer params) {
        this.gl20.glGetUniformiv(program, location, params);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public int glGetUniformLocation(int program, String name) {
        return this.gl20.glGetUniformLocation(program, name);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glGetVertexAttribfv(int index, int pname, FloatBuffer params) {
        this.gl20.glGetVertexAttribfv(index, pname, params);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glGetVertexAttribiv(int index, int pname, IntBuffer params) {
        this.gl20.glGetVertexAttribiv(index, pname, params);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glGetVertexAttribPointerv(int index, int pname, Buffer pointer) {
        this.gl20.glGetVertexAttribPointerv(index, pname, pointer);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public boolean glIsBuffer(int buffer) {
        return this.gl20.glIsBuffer(buffer);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public boolean glIsEnabled(int cap) {
        return this.gl20.glIsEnabled(cap);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public boolean glIsFramebuffer(int framebuffer) {
        return this.gl20.glIsFramebuffer(framebuffer);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public boolean glIsProgram(int program) {
        return this.gl20.glIsProgram(program);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public boolean glIsRenderbuffer(int renderbuffer) {
        return this.gl20.glIsRenderbuffer(renderbuffer);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public boolean glIsShader(int shader) {
        return this.gl20.glIsShader(shader);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public boolean glIsTexture(int texture) {
        return this.gl20.glIsTexture(texture);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glLinkProgram(int program) {
        this.gl20.glLinkProgram(program);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glReleaseShaderCompiler() {
        this.gl20.glReleaseShaderCompiler();
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glRenderbufferStorage(int target, int internalformat, int width, int height) {
        this.gl20.glRenderbufferStorage(target, internalformat, width, height);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glSampleCoverage(float value, boolean invert) {
        this.gl20.glSampleCoverage(value, invert);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glShaderBinary(int n, IntBuffer shaders, int binaryformat, Buffer binary, int length) {
        this.gl20.glShaderBinary(n, shaders, binaryformat, binary, length);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glShaderSource(int shader, String string) {
        this.gl20.glShaderSource(shader, string);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glStencilFuncSeparate(int face, int func, int ref, int mask) {
        this.gl20.glStencilFuncSeparate(face, func, ref, mask);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glStencilMaskSeparate(int face, int mask) {
        this.gl20.glStencilMaskSeparate(face, mask);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glStencilOpSeparate(int face, int fail, int zfail, int zpass) {
        this.gl20.glStencilOpSeparate(face, fail, zfail, zpass);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glTexParameterfv(int target, int pname, FloatBuffer params) {
        this.gl20.glTexParameterfv(target, pname, params);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glTexParameteri(int target, int pname, int param) {
        this.gl20.glTexParameteri(target, pname, param);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glTexParameteriv(int target, int pname, IntBuffer params) {
        this.gl20.glTexParameteriv(target, pname, params);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glUniform1f(int location, float x) {
        this.gl20.glUniform1f(location, x);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glUniform1fv(int location, int count, FloatBuffer v) {
        this.gl20.glUniform1fv(location, count, v);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glUniform1fv(int location, int count, float[] v, int offset) {
        this.gl20.glUniform1fv(location, count, v, offset);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glUniform1i(int location, int x) {
        this.gl20.glUniform1i(location, x);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glUniform1iv(int location, int count, IntBuffer v) {
        this.gl20.glUniform1iv(location, count, v);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glUniform1iv(int location, int count, int[] v, int offset) {
        this.gl20.glUniform1iv(location, count, v, offset);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glUniform2f(int location, float x, float y) {
        this.gl20.glUniform2f(location, x, y);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glUniform2fv(int location, int count, FloatBuffer v) {
        this.gl20.glUniform2fv(location, count, v);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glUniform2fv(int location, int count, float[] v, int offset) {
        this.gl20.glUniform2fv(location, count, v, offset);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glUniform2i(int location, int x, int y) {
        this.gl20.glUniform2i(location, x, y);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glUniform2iv(int location, int count, IntBuffer v) {
        this.gl20.glUniform2iv(location, count, v);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glUniform2iv(int location, int count, int[] v, int offset) {
        this.gl20.glUniform2iv(location, count, v, offset);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glUniform3f(int location, float x, float y, float z) {
        this.gl20.glUniform3f(location, x, y, z);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glUniform3fv(int location, int count, FloatBuffer v) {
        this.gl20.glUniform3fv(location, count, v);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glUniform3fv(int location, int count, float[] v, int offset) {
        this.gl20.glUniform3fv(location, count, v, offset);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glUniform3i(int location, int x, int y, int z) {
        this.gl20.glUniform3i(location, x, y, z);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glUniform3iv(int location, int count, IntBuffer v) {
        this.gl20.glUniform3iv(location, count, v);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glUniform3iv(int location, int count, int[] v, int offset) {
        this.gl20.glUniform3iv(location, count, v, offset);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glUniform4f(int location, float x, float y, float z, float w) {
        this.gl20.glUniform4f(location, x, y, z, w);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glUniform4fv(int location, int count, FloatBuffer v) {
        this.gl20.glUniform4fv(location, count, v);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glUniform4fv(int location, int count, float[] v, int offset) {
        this.gl20.glUniform4fv(location, count, v, offset);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glUniform4i(int location, int x, int y, int z, int w) {
        this.gl20.glUniform4i(location, x, y, z, w);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glUniform4iv(int location, int count, IntBuffer v) {
        this.gl20.glUniform4iv(location, count, v);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glUniform4iv(int location, int count, int[] v, int offset) {
        this.gl20.glUniform4iv(location, count, v, offset);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glUniformMatrix2fv(int location, int count, boolean transpose, FloatBuffer value) {
        this.gl20.glUniformMatrix2fv(location, count, transpose, value);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glUniformMatrix2fv(int location, int count, boolean transpose, float[] value, int offset) {
        this.gl20.glUniformMatrix2fv(location, count, transpose, value, offset);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glUniformMatrix3fv(int location, int count, boolean transpose, FloatBuffer value) {
        this.gl20.glUniformMatrix3fv(location, count, transpose, value);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glUniformMatrix3fv(int location, int count, boolean transpose, float[] value, int offset) {
        this.gl20.glUniformMatrix3fv(location, count, transpose, value, offset);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glUniformMatrix4fv(int location, int count, boolean transpose, FloatBuffer value) {
        this.gl20.glUniformMatrix4fv(location, count, transpose, value);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glUniformMatrix4fv(int location, int count, boolean transpose, float[] value, int offset) {
        this.gl20.glUniformMatrix4fv(location, count, transpose, value, offset);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glUseProgram(int program) {
        this.gl20.glUseProgram(program);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glValidateProgram(int program) {
        this.gl20.glValidateProgram(program);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glVertexAttrib1f(int indx, float x) {
        this.gl20.glVertexAttrib1f(indx, x);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glVertexAttrib1fv(int indx, FloatBuffer values) {
        this.gl20.glVertexAttrib1fv(indx, values);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glVertexAttrib2f(int indx, float x, float y) {
        this.gl20.glVertexAttrib2f(indx, x, y);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glVertexAttrib2fv(int indx, FloatBuffer values) {
        this.gl20.glVertexAttrib2fv(indx, values);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glVertexAttrib3f(int indx, float x, float y, float z) {
        this.gl20.glVertexAttrib3f(indx, x, y, z);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glVertexAttrib3fv(int indx, FloatBuffer values) {
        this.gl20.glVertexAttrib3fv(indx, values);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glVertexAttrib4f(int indx, float x, float y, float z, float w) {
        this.gl20.glVertexAttrib4f(indx, x, y, z, w);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glVertexAttrib4fv(int indx, FloatBuffer values) {
        this.gl20.glVertexAttrib4fv(indx, values);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glVertexAttribPointer(int indx, int size, int type, boolean normalized, int stride, Buffer ptr) {
        this.gl20.glVertexAttribPointer(indx, size, type, normalized, stride, ptr);
    }

    @Override // com.badlogic.gdx.graphics.GL20
    public void glVertexAttribPointer(int indx, int size, int type, boolean normalized, int stride, int ptr) {
        this.gl20.glVertexAttribPointer(indx, size, type, normalized, stride, ptr);
    }
}
