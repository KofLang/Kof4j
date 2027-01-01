package dev.kof.compiler.js;

/**
 * Runtime JS do {@code kof.media} (A14/#1159): as faces Image/Audio/Video/Mic
 * delegam ao host ({@code kof_platform.media_*}, KofJsMediaBridge /
 * KofJsMediaVideoBridge — o MESMO ImageIO/WAV/sondagem MP4 do runtime JVM,
 * sobre a JVM do KofJsRunner). Sem host (browser) o Proxy honesto do
 * {@code kof_platform} lança erro nomeado (R7), nunca stub.
 */
final class JsRuntimeMedia {

    private JsRuntimeMedia() {}

    static String MEDIA_RUNTIME = """
            // ── kof.media (A14/#1159) — host JDK (KofJsMediaBridge) ─────────
            function kofMediaIntArray(v) {
                if (v == null) return null;
                const out = [];
                let n = 0;
                try {
                    if (typeof v.length === "number") n = v.length;
                    else if (typeof v.size === "function") n = v.size();
                } catch (e) { n = 0; }
                for (let i = 0; i < n; i++) {
                    out.push(Number(typeof v.get === "function" ? v.get(i) : v[i]));
                }
                return out;
            }
            function kofMediaStringList(v) {
                if (v == null) return [];
                const out = [];
                const n = typeof v.size === "function" ? v.size() : (v.length || 0);
                for (let i = 0; i < n; i++) {
                    out.push(String(typeof v.get === "function" ? v.get(i) : v[i]));
                }
                return out;
            }
            export function kof_media_image_open(path) {
                return kof_platform.media_image_open(String(path));
            }
            export function kof_media_image_width(id) {
                return kof_platform.media_image_width(id);
            }
            export function kof_media_image_height(id) {
                return kof_platform.media_image_height(id);
            }
            export function kof_media_image_format(id) {
                return kof_platform.media_image_format(id);
            }
            export function kof_media_image_save(id, path) {
                return kof_platform.media_image_save(id, String(path));
            }
            export function kof_media_image_save_fmt(id, path, fmt) {
                return kof_platform.media_image_save_fmt(id, String(path), String(fmt));
            }
            export function kof_media_image_data_uri(id) {
                return kof_platform.media_image_data_uri(id);
            }
            export function kof_media_image_bytes(id) {
                return kofMediaIntArray(kof_platform.media_image_bytes(id));
            }
            export function kof_media_image_bytes_fmt(id, fmt) {
                return kofMediaIntArray(kof_platform.media_image_bytes_fmt(id, String(fmt)));
            }
            export function kof_media_image_close(id) {
                kof_platform.media_image_close(id);
            }
            export function kof_media_audio_open_wav(path) {
                return kof_platform.media_audio_open_wav(String(path));
            }
            export function kof_media_audio_sample_rate(id) {
                return kof_platform.media_audio_sample_rate(id);
            }
            export function kof_media_audio_duration_ms(id) {
                return kof_platform.media_audio_duration_ms(id);
            }
            export function kof_media_audio_save_wav(id, path) {
                return kof_platform.media_audio_save_wav(id, String(path));
            }
            export function kof_media_audio_pcm_bytes(id) {
                return kofMediaIntArray(kof_platform.media_audio_pcm_bytes(id));
            }
            export function kof_media_video_open(path) {
                return kof_platform.media_video_open(String(path));
            }
            export function kof_media_video_path(id) {
                return kof_platform.media_video_path(id);
            }
            export function kof_media_video_size(id) {
                return kof_platform.media_video_size(id);
            }
            export function kof_media_video_format(id) {
                return kof_platform.media_video_format(id);
            }
            export function kof_media_video_duration_ms(id) {
                return kof_platform.media_video_duration_ms(id);
            }
            export function kof_media_video_bytes(id) {
                return kofMediaIntArray(kof_platform.media_video_bytes(id));
            }
            export function kof_media_video_close(id) {
                kof_platform.media_video_close(id);
            }
            export function kof_media_mic_record(seconds) {
                return kof_platform.media_mic_record(seconds);
            }
            export function kof_media_mic_list() {
                return kofMediaStringList(kof_platform.media_mic_list());
            }
            """;
}
