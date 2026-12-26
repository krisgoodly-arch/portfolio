using System.Globalization;
using System.Text.Json;

// Compact .NET 8 CSV revenue aggregator & JSON report exporter.
var rows = new List<(string Channel, decimal Amount)>
{
    ("Organic", 14250.00m),
    ("Ads", 9840.50m),
    ("Organic", 6120.25m),
    ("Referral", 4380.00m),
};

var summary = rows
    .GroupBy(r => r.Channel)
    .Select(g => new { Channel = g.Key, Total = g.Sum(x => x.Amount), Count = g.Count() })
    .OrderByDescending(x => x.Total)
    .ToList();

var report = new
{
    GeneratedAtUtc = DateTime.UtcNow.ToString("O", CultureInfo.InvariantCulture),
    GrandTotal = rows.Sum(r => r.Amount),
    ByChannel = summary
};

Console.WriteLine(JsonSerializer.Serialize(report, new JsonSerializerOptions { WriteIndented = true }));
