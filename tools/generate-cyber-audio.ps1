param([Parameter(Mandatory = $true)][string]$ProjectRoot)

$source = @'
using System;
using System.IO;

public static class CyberAudioGenerator {
    const int Rate = 22050;
    static uint noiseState = 0x404CAFEu;

    static double Noise() {
        noiseState = noiseState * 1664525u + 1013904223u;
        return ((noiseState >> 8) / 8388607.5) - 1.0;
    }

    static double Saw(double phase) => 2.0 * (phase - Math.Floor(phase + 0.5));
    static double Square(double phase) => Math.Sin(phase * Math.PI * 2.0) >= 0 ? 1.0 : -1.0;
    static double Clamp(double value) => Math.Max(-1.0, Math.Min(1.0, value));

    static void Write(string path, double seconds, Func<int, double> sample) {
        int count = (int)(seconds * Rate);
        Directory.CreateDirectory(Path.GetDirectoryName(path));
        using var stream = File.Create(path);
        using var writer = new BinaryWriter(stream);
        int dataSize = count * 2;
        writer.Write(new[] {'R','I','F','F'});
        writer.Write(36 + dataSize);
        writer.Write(new[] {'W','A','V','E'});
        writer.Write(new[] {'f','m','t',' '});
        writer.Write(16); writer.Write((short)1); writer.Write((short)1);
        writer.Write(Rate); writer.Write(Rate * 2); writer.Write((short)2); writer.Write((short)16);
        writer.Write(new[] {'d','a','t','a'}); writer.Write(dataSize);
        for (int i = 0; i < count; i++) writer.Write((short)(Clamp(sample(i)) * 32767));
    }

    public static void Generate(string projectRoot) {
        string sfx = Path.Combine(projectRoot, "assets", "audio", "sfx");
        string music = Path.Combine(projectRoot, "assets", "audio", "music");

        Write(Path.Combine(sfx, "player-shot.wav"), .085, i => {
            double t = i / (double)Rate, p = t / .085, f = 1180 - p * 570;
            return (Square(t * f) * .30 + Math.Sin(t * f * Math.PI * 4) * .22) * (1 - p) + Noise() * .025;
        });
        Write(Path.Combine(sfx, "enemy-shot.wav"), .13, i => {
            double t = i / (double)Rate, p = t / .13, f = 340 - p * 130;
            return (Saw(t * f) * .34 + Square(t * f * .5) * .16) * (1 - p);
        });
        Write(Path.Combine(sfx, "impact.wav"), .095, i => {
            double t = i / (double)Rate, p = t / .095;
            return (Noise() * .42 + Math.Sin(t * 760 * Math.PI * 2) * .18) * Math.Pow(1 - p, 2);
        });
        Write(Path.Combine(sfx, "explosion.wav"), .58, i => {
            double t = i / (double)Rate, p = t / .58, f = 115 - p * 72;
            double rumble = Math.Sin(t * f * Math.PI * 2) * .36 + Math.Sin(t * f * .51 * Math.PI * 2) * .25;
            return (rumble + Noise() * (.55 - p * .3)) * Math.Pow(1 - p, 1.7);
        });
        Write(Path.Combine(sfx, "pickup.wav"), .28, i => {
            double t = i / (double)Rate, p = t / .28;
            int step = Math.Min(2, (int)(t / .085));
            double f = new[]{523.25, 659.25, 987.77}[step];
            return (Square(t * f) * .18 + Math.Sin(t * f * Math.PI * 2) * .30) * (1 - p);
        });
        Write(Path.Combine(sfx, "shield-on.wav"), .48, i => {
            double t = i / (double)Rate, p = t / .48, f = 180 + p * 880;
            return (Math.Sin(t * f * Math.PI * 2) * .31 + Square(t * 90) * .10) * Math.Sin(p * Math.PI);
        });
        Write(Path.Combine(sfx, "shield-hit.wav"), .12, i => {
            double t = i / (double)Rate, p = t / .12;
            return (Math.Sin(t * 1320 * Math.PI * 2) * .28 + Noise() * .2) * (1 - p);
        });
        Write(Path.Combine(sfx, "emp.wav"), .92, i => {
            double t = i / (double)Rate, p = t / .92, f = 1320 * Math.Pow(.12, p);
            double zap = Math.Sin(t * f * Math.PI * 2) * .34 + Saw(t * (95 + p * 80)) * .17;
            return (zap + Noise() * .12 * (1 - p)) * Math.Sin(Math.Min(1, p * 8) * Math.PI / 2) * (1 - p);
        });
        Write(Path.Combine(sfx, "wave-clear.wav"), .72, i => {
            double t = i / (double)Rate, p = t / .72;
            double f = t < .18 ? 329.63 : t < .36 ? 440.0 : t < .54 ? 554.37 : 659.25;
            return (Square(t * f) * .12 + Math.Sin(t * f * Math.PI * 2) * .27) * Math.Pow(1 - p, .45);
        });
        Write(Path.Combine(sfx, "boss-alert.wav"), 1.12, i => {
            double t = i / (double)Rate, p = t / 1.12;
            double siren = 150 + 58 * Math.Sin(t * Math.PI * 3.2);
            double hit = Math.Exp(-t * 8) * (Math.Sin(t * 68 * Math.PI * 2) + Noise() * .45);
            return Math.Sin(t * siren * Math.PI * 2) * .28 * (1 - p) + hit * .38;
        });
        Write(Path.Combine(sfx, "ui-confirm.wav"), .09, i => {
            double t = i / (double)Rate, p = t / .09;
            return Math.Sin(t * 720 * Math.PI * 2) * .25 * (1 - p);
        });

        const double bpm = 168.0;
        double beat = 60.0 / bpm;
        double duration = beat * 32.0;
        double[] roots = {55.0, 65.406, 73.416, 49.0, 55.0, 65.406, 82.407, 73.416};
        Write(Path.Combine(music, "factory-revolt-loop.wav"), duration, i => {
            double t = i / (double)Rate;
            double beatPos = t / beat;
            int beatIndex = (int)Math.Floor(beatPos);
            double inBeat = beatPos - beatIndex;
            int bar = (beatIndex / 4) % 8;
            double root = roots[bar];
            double kick = (beatIndex % 4 == 0 || beatIndex % 4 == 2)
                ? Math.Sin(t * (76 - inBeat * 38) * Math.PI * 2) * Math.Exp(-inBeat * 9) * .48 : 0;
            double snare = (beatIndex % 4 == 1 || beatIndex % 4 == 3)
                ? Noise() * Math.Exp(-inBeat * 14) * .28 : 0;
            double eighth = (beatPos * 2) - Math.Floor(beatPos * 2);
            double hat = Noise() * Math.Exp(-eighth * 24) * .055;
            double bass = Saw(t * root) * .16 + Square(t * root * .5) * .08;
            double sixteenth = (beatPos * 4) - Math.Floor(beatPos * 4);
            int arpStep = ((int)Math.Floor(beatPos * 4)) % 4;
            double arpFreq = root * new[]{4.0, 6.0, 8.0, 6.0}[arpStep];
            double arp = Square(t * arpFreq) * Math.Exp(-sixteenth * 5) * .055;
            double loopFade = Math.Min(1.0, Math.Min(t / .018, (duration - t) / .018));
            return (kick + snare + hat + bass + arp) * .72 * Math.Max(0, loopFade);
        });
    }
}
'@

Add-Type -TypeDefinition $source -Language CSharp
[CyberAudioGenerator]::Generate($ProjectRoot)
Write-Output 'Cyberpunk audio generated.'
