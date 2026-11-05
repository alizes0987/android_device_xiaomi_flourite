# Run in a subshell so envsetup keeps its working directory and shell options.
(
    if [ -z "${T:-}" ] || [ ! -f "$T/build/envsetup.sh" ]; then
        printf '%s\n' 'Flourite: source build/envsetup.sh from the Android tree.' >&2
        exit 1
    fi

    bash "$T/device/xiaomi/flourite/apply_source_patches.sh" "$T"
)
