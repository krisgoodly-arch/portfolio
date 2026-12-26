using System.Globalization;
using System.Text.Json;

// .NET 8 CSV revenue aggregator & JSON report exporter.
var inputPath = args.Length > 0 ? args[0] : "sales.csv";
var outputPath = args.Length > 1 ? args[1] : "report.json";

if (!File.Exists(inputPath))
{
    Console.Error.WriteLine($"Input file not found: {inputPath}");
    return 1;
}

var rows = File.ReadLines(inputPath)
    .Skip(1)
    .Where(line => !string.IsNullOrWhiteSpace(line))
    .Select(line => line.Split(','))
    .Where(parts => parts.Length == 2 && decimal.TryParse(parts[1], NumberStyles.Number, CultureInfo.InvariantCulture, out _))
    .Select(parts => (Channel: parts[0].Trim(), Amount: decimal.Parse(parts[1], CultureInfo.InvariantCulture)))
    .ToList();

var grandTotal = rows.Sum(r => r.Amount);
var byChannel = rows
    .GroupBy(r => r.Channel)
    .Select(g => new
    {
        Channel = g.Key,
        Total = g.Sum(x => x.Amount),
        SharePct = grandTotal > 0 ? Math.Round(g.Sum(x => x.Amount) / grandTotal * 100m, 2) : 0m,
        Count = g.Count()
    })
    .OrderByDescending(x => x.Total)
    .ToList();

var report = new
{
    GeneratedAtUtc = DateTime.UtcNow.ToString("O", CultureInfo.InvariantCulture),
    SourceFile = inputPath,
    GrandTotal = grandTotal,
    ByChannel = byChannel
};

var json = JsonSerializer.Serialize(report, new JsonSerializerOptions { WriteIndented = true });
File.WriteAllText(outputPath, json);
Console.WriteLine(json);
Console.WriteLine($"Saved report to {outputPath}");
return 0;
