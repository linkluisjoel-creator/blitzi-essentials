// Blitzi Key-Generator für Windows.
// Packt den Keygen (index.html) aus und öffnet ihn als eigenes App-Fenster in Microsoft Edge
// (ist auf jedem Windows 10/11 dabei). Eigenes Profil -> die Daten bleiben beim nächsten Start erhalten.
// Der private Schlüssel steckt NICHT in diesem Programm – er wird beim ersten Start eingegeben.
using System;
using System.Diagnostics;
using System.IO;
using System.Reflection;
using System.Windows.Forms;
using Microsoft.Win32;

[assembly: AssemblyTitle("Blitzi Keygen")]
[assembly: AssemblyProduct("Blitzi Keygen")]
[assembly: AssemblyVersion("1.0.0.0")]

static class BlitziKeygen
{
    [STAThread]
    static void Main()
    {
        try
        {
            string root = Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.LocalApplicationData), "BlitziKeygen");
            string app = Path.Combine(root, "app");
            Directory.CreateDirectory(app);
            string html = Path.Combine(app, "index.html");
            using (Stream s = Assembly.GetExecutingAssembly().GetManifestResourceStream("index.html"))
            using (FileStream f = File.Create(html)) s.CopyTo(f);   // immer neu schreiben (Updates)

            string url = new Uri(html).AbsoluteUri;
            string browser = FindBrowser();
            if (browser == null)
            {
                Process.Start(url);   // Notlösung: Standard-Browser
                return;
            }
            string profile = Path.Combine(root, "profil");
            var psi = new ProcessStartInfo(browser,
                "--app=\"" + url + "\" --user-data-dir=\"" + profile + "\" --window-size=1120,820 --no-first-run --no-default-browser-check");
            psi.UseShellExecute = false;
            Process.Start(psi);
        }
        catch (Exception e)
        {
            MessageBox.Show("Blitzi Keygen konnte nicht starten:\n" + e.Message, "Blitzi Keygen", MessageBoxButtons.OK, MessageBoxIcon.Error);
        }
    }

    static string FindBrowser()
    {
        foreach (string exe in new[] { "msedge.exe", "chrome.exe" })
        {
            foreach (RegistryKey hive in new[] { Registry.CurrentUser, Registry.LocalMachine })
            {
                using (RegistryKey k = hive.OpenSubKey(@"SOFTWARE\Microsoft\Windows\CurrentVersion\App Paths\" + exe))
                {
                    string p = k == null ? null : k.GetValue("") as string;
                    if (!string.IsNullOrEmpty(p) && File.Exists(p.Trim('"'))) return p.Trim('"');
                }
            }
        }
        foreach (string p in new[] {
            @"%ProgramFiles(x86)%\Microsoft\Edge\Application\msedge.exe",
            @"%ProgramFiles%\Microsoft\Edge\Application\msedge.exe",
            @"%ProgramFiles%\Google\Chrome\Application\chrome.exe",
            @"%LocalAppData%\Google\Chrome\Application\chrome.exe" })
        {
            string f = Environment.ExpandEnvironmentVariables(p);
            if (File.Exists(f)) return f;
        }
        return null;
    }
}
