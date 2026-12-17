using System.Collections.ObjectModel;

namespace QFortera.DataGuard;

/// <summary>Default-deny projection of a flat, stable string dictionary; not a general DLP scanner.</summary>
public sealed class DataGuard
{
    private readonly Dictionary<string, FieldRule> _rules = new(StringComparer.Ordinal);

    public DataGuard(IReadOnlyDictionary<string, FieldRule> rules)
    {
        if (rules is null || rules.Count is < 1 or > 32) throw new ArgumentException("Invalid policy");
        foreach (var (key, rule) in rules)
        {
            if (!ValidKey(key) || rule is null || _rules.Count >= 32 || !_rules.TryAdd(key, rule))
                throw new ArgumentException("Invalid policy");
        }
        if (_rules.Count == 0) throw new ArgumentException("Invalid policy");
    }

    /// <summary>Unknown and invalid fields disappear. Oversized or ambiguous input yields no partial result.</summary>
    public IReadOnlyDictionary<string, string> Project(IReadOnlyDictionary<string, string?> input)
    {
        if (input is null || input.Count > 128) throw new ArgumentException("Invalid input");
        var output = new SortedDictionary<string, string>(StringComparer.Ordinal);
        var seen = new HashSet<string>(StringComparer.Ordinal);
        var count = 0;
        foreach (var (key, value) in input)
        {
            if (++count > 128) throw new ArgumentException("Invalid input");
            if (!ValidKey(key) || !_rules.TryGetValue(key, out var rule)) continue;
            if (!seen.Add(key)) throw new ArgumentException("Ambiguous input");
            if (rule.Accepts(value)) output.Add(key, value!);
        }
        return new ReadOnlyDictionary<string, string>(output);
    }

    private static bool ValidKey(string? key)
    {
        if (key is null || key.Length is < 1 or > 64 || !FieldRule.AsciiLetter(key[0])) return false;
        for (var i = 1; i < key.Length; i++) if (!FieldRule.TokenChar(key[i])) return false;
        return true;
    }
}
