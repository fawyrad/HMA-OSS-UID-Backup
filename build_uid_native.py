"""Build the ARM64-only HMA/UID loader with the FuseFixer extension."""
from pathlib import Path
import os
import platform
import subprocess

root = Path(__file__).resolve().parent


def locate_toolchain() -> Path:
    explicit = os.environ.get('NDK_TOOLCHAIN')
    if explicit:
        return Path(explicit)
    home = os.environ.get('ANDROID_NDK_HOME') or os.environ.get('ANDROID_NDK_ROOT')
    if not home:
        raise SystemExit('Set ANDROID_NDK_HOME or NDK_TOOLCHAIN to Android NDK r27c')
    if os.name == 'nt':
        host = 'windows-x86_64'
    elif platform.system() == 'Darwin':
        host = 'darwin-x86_64'
    else:
        host = 'linux-x86_64'
    return Path(home) / 'toolchains/llvm/prebuilt' / host


toolchain = locate_toolchain()
runtime = root / 'uid-native/runtime'
fusefixer = runtime / 'fusefixer'
dobby_header = root / 'uid-native/prebuilt/include'
dobby_lib = root / 'uid-native/prebuilt/arm64-v8a/libdobby.a'

host_arch = platform.machine().lower()
running_ndk_binary = host_arch in ('x86_64', 'amd64') or os.name == 'nt' or platform.system() == 'Darwin'
if running_ndk_binary:
    cxx = toolchain / ('bin/clang++.exe' if os.name == 'nt' else 'bin/clang++')
    cc = toolchain / ('bin/clang.exe' if os.name == 'nt' else 'bin/clang')
    host_flags: list[str] = []
    unwind = None
else:
    # The NDK's prebuilt compiler is x86_64. On an ARM64 host use the system
    # clang against the NDK sysroot and supply the NDK's unwind runtime.
    cxx = Path(os.environ.get('HOST_CXX', '/usr/bin/clang++'))
    cc = Path(os.environ.get('HOST_CC', '/usr/bin/clang'))
    resource_root = toolchain / 'lib/clang'
    resource_dirs = sorted(
        (p for p in resource_root.iterdir() if p.is_dir()),
        key=lambda p: p.name,
    )
    if not resource_dirs:
        raise SystemExit(f'No clang resource directory under {resource_root}')
    resource_dir = resource_dirs[-1]
    unwind = resource_dir / 'lib/linux/aarch64/libunwind.a'
    if not unwind.is_file():
        raise SystemExit(f'Missing unwind runtime: {unwind}')
    host_flags = [
        '-resource-dir', str(resource_dir),
        '-rtlib=compiler-rt',
        '-fuse-ld=lld',
    ]

sysroot = toolchain / 'sysroot'
target = 'aarch64-linux-android29'
out = root / 'uid-native/build'
out.mkdir(parents=True, exist_ok=True)
objects = out / 'obj'
objects.mkdir(parents=True, exist_ok=True)

# xz-embedded is C and must be compiled as C. The rest of FuseFixer is C++17.
c_sources = [
    fusefixer / 'elf_parser/xz-embedded/xz_crc32.c',
    fusefixer / 'elf_parser/xz-embedded/xz_crc64.c',
    fusefixer / 'elf_parser/xz-embedded/xz_dec_lzma2.c',
    fusefixer / 'elf_parser/xz-embedded/xz_dec_stream.c',
]
c_objects = []
for source in c_sources:
    object_file = objects / (source.name + '.o')
    cmd = [
        str(cc), f'--target={target}', '--sysroot=' + str(sysroot),
        '-std=c11', '-O2', '-fPIC', '-DNDEBUG',
        '-I' + str(fusefixer / 'elf_parser/include'),
        '-I' + str(fusefixer / 'elf_parser/xz-embedded'),
        '-c', str(source), '-o', str(object_file),
    ]
    subprocess.run(cmd, check=True)
    c_objects.append(str(object_file))

sources = [
    runtime / 'main.cpp',
    runtime / 'dex.cpp',
    runtime / 'atexit.cpp',
    runtime / 'uid_filter.cpp',
    runtime / 'uid_broker.cpp',
    runtime / 'fusefixer_bridge.cpp',
    fusefixer / 'fusefixer.cpp',
    fusefixer / 'elf_parser/elf_parser.cc',
    fusefixer / 'maps_scan/maps_scan.cpp',
]
includes = [
    runtime,
    fusefixer,
    fusefixer / 'include',
    fusefixer / 'elf_parser/include',
    fusefixer / 'elf_parser/xz-embedded',
    fusefixer / 'maps_scan/include',
    dobby_header,
]

cmd = [
    str(cxx), f'--target={target}', '--sysroot=' + str(sysroot),
    *host_flags,
    '-shared', '-fPIC', '-std=c++20', '-O2', '-DNDEBUG',
    '-fvisibility=hidden', '-fvisibility-inlines-hidden',
    '-fno-rtti', '-fdata-sections', '-ffunction-sections',
    '-static-libstdc++',
    '-Wl,--gc-sections', '-Wl,--exclude-libs,ALL', '-Wl,-Bsymbolic',
    '-Wl,-z,max-page-size=16384', '-Wl,--no-undefined',
    '-Wl,--version-script=' + str(root / 'uid-native/exports.map'),
    '-o', str(out / 'arm64-v8a.so'),
]
for include in includes:
    cmd.append('-I' + str(include))
cmd += [str(source) for source in sources]
cmd += c_objects
cmd.append(str(dobby_lib))
if unwind is not None:
    cmd.append(str(unwind))
cmd += ['-llog', '-ldl']

subprocess.run(cmd, check=True)
print(f'Built {out / "arm64-v8a.so"}: {(out / "arm64-v8a.so").stat().st_size} bytes')
