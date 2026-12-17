namespace QFortera.DataGuard;

/// <summary>Immutable, explicitly reviewed field policy.</summary>
public sealed class FieldRule
{
    private readonly HashSet<string>? _allowed;
    private readonly int _min;
    private readonly int _max;

    private FieldRule(HashSet<string>? allowed, int min, int max) =>
        (_allowed, _min, _max) = (allowed, min, max);

    public static FieldRule OneOf(params string[] values)
    {
        if (values is null || values.Length is < 1 or > 32)
            throw new ArgumentException("Invalid literal rule");
        var copy = new HashSet<string>(StringComparer.Ordinal);
        foreach (var value in values)
            if (!ValidLiteral(value) || !copy.Add(value))
                throw new ArgumentException("Invalid literal rule");
        return new FieldRule(copy, 0, 0);
    }

    public static FieldRule Integer(int min, int max)
    {
        if (min < 0 || max < min) throw new ArgumentException("Invalid integer rule");
        return new FieldRule(null, min, max);
    }

    internal static bool AsciiLetter(char c) => c is >= 'A' and <= 'Z' or >= 'a' and <= 'z';
    internal static bool TokenChar(char c) => AsciiLetter(c) || c is >= '0' and <= '9' or '.' or '_' or '-';

    private static bool ValidLiteral(string? value)
    {
        if (value is null || value.Length is < 1 or > 64) return false;
        foreach (var c in value) if (!TokenChar(c)) return false;
        return true;
    }

    internal bool Accepts(string? value)
    {
        if (value is null || value.Length is < 1 or > 64) return false;
        if (_allowed is not null) return _allowed.Contains(value);
        if (value.Length > 10 || value.Length > 1 && value[0] == '0') return false;
        long n = 0;
        foreach (var c in value)
        {
            if (c is < '0' or > '9') return false;
            n = n * 10 + c - '0';
        }
        return n >= _min && n <= _max;
    }
}
