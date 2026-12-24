"""Builds EvoCapes-<version>.jar: build.py <jdk 9..21> <netty 4 jar> <output folder>. One jar for Forge 1.6.4 to 1.12.2.
`stubs` holds the signatures of the few Forge and LWJGL classes named in the source; they do not go into the jar."""
import glob, os, shutil, subprocess, sys, tempfile, zipfile
jdk, netty, out = sys.argv[1:4]
here = os.path.dirname(os.path.abspath(__file__))
java = lambda d: glob.glob(os.path.join(here, d, '**', '*.java'), recursive=True)
with tempfile.TemporaryDirectory(dir=out) as t:
    stubs, classes = os.path.join(t, 's'), os.path.join(t, 'c')
    javac = [os.path.join(jdk, 'bin', 'javac'), '-encoding', 'UTF-8', '--release', '8', '-Xlint:-options', '-g:source,lines']
    subprocess.run(javac + ['-d', stubs] + java('stubs'), check=True)
    subprocess.run(javac + ['-cp', stubs + os.pathsep + netty, '-d', classes] + java('src'), check=True)
    jar = os.path.join(out, 'EvoCapes-1.1.jar')
    with zipfile.ZipFile(jar, 'w', zipfile.ZIP_DEFLATED) as z:
        def put(name, data): z.writestr(zipfile.ZipInfo(name, (2026, 12, 23, 0, 0, 0)), data, zipfile.ZIP_DEFLATED)
        put('META-INF/MANIFEST.MF', b'Manifest-Version: 1.0\r\n\r\n')
        put('mcmod.info', open(os.path.join(here, 'resources', 'mcmod.info'), 'rb').read())
        for f in sorted(glob.glob(os.path.join(classes, 'evocapes', '*.class'))):
            b = bytearray(open(f, 'rb').read())
            b[7] = 50  # Java 6: the class readers of the old loaders know no later one
            put('evocapes/' + os.path.basename(f), bytes(b))
    print(jar, os.path.getsize(jar))
