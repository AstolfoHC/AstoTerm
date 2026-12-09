#!/data/data/com.termux/files/usr/bin/bash
# AstoTerm color test: 16 ANSI colors, 256-color cube and 24-bit true color.
# Run it inside an AstoTerm session to verify the rendering pipeline.

printf '\n=== 16 ANSI colors ===\n'
for i in $(seq 0 15); do
    printf '\e[48;5;%dm  %2d  \e[0m' "$i" "$i"
    [ $((i % 8)) -eq 7 ] && printf '\n'
done

printf '\n=== 256-color cube ===\n'
for i in $(seq 16 231); do
    printf '\e[48;5;%dm  \e[0m' "$i"
    [ $(((i - 15) % 36)) -eq 0 ] && printf '\n'
done

printf '\n=== 24-bit true color ===\n'
for r in 0 64 128 192 255; do
    for g in 0 64 128 192 255; do
        for b in 0 64 128 192 255; do
            printf '\e[48;2;%d;%d;%dm  \e[0m' "$r" "$g" "$b"
        done
    done
    printf '\n'
done

printf '\n=== Text styles ===\n'
printf '\e[1mBold\e[0m  \e[2mDim\e[0m  \e[3mItalic\e[0m  \e[4mUnderline\e[0m  \e[7mInverse\e[0m  \e[9mStrikethrough\e[0m\n'
printf 'TERM=%s  COLORTERM=%s\n\n' "$TERM" "$COLORTERM"
