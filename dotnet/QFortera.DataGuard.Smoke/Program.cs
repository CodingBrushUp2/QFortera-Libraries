using QFortera.DataGuard;

static void Check(bool condition, string name)
{
    if (!condition) throw new InvalidOperationException(name);
}
static void Rejects(Action action, string name)
{
    try { action(); } catch (ArgumentException) { return; }
    throw new InvalidOperationException(name);
}
static Dictionary<string, string?> Parse(string text)
{
    var result = new Dictionary<string, string?>(StringComparer.Ordinal);
    if (text.Length == 0) return result;
    foreach (var pair in text.Split(';'))
    {
        var parts = pair.Split('=', 2);
        string key = parts[0].Replace("\\n", "\n").Replace("\\r", "\r");
        result.Add(key, parts[1] == "~" ? null : parts[1].Replace("\\n", "\n").Replace("\\r", "\r"));
    }
    return result;
}
var policy = new Dictionary<string, FieldRule>(StringComparer.Ordinal)
{
    ["method"] = FieldRule.OneOf("GET", "POST"),
    ["status"] = FieldRule.Integer(100, 599),
    ["elapsedMs"] = FieldRule.Integer(0, 600000)
};
var guard = new DataGuard(policy);
policy.Clear();
var count = 0;
foreach (var line in File.ReadLines(args[0]))
{
    var parts = line.Split('\t');
    var input = Parse(parts[1]);
    var before = input.ToArray();
    var expected = Parse(parts[2]);
    var actual = guard.Project(input);
    Check(actual.Count == expected.Count && actual.All(x => expected.TryGetValue(x.Key, out var v) && x.Value == v), parts[0]);
    Check(actual.Keys.SequenceEqual(expected.Keys), parts[0] + " order");
    Check(input.SequenceEqual(before), parts[0] + " no mutation");
    count++;
}
var caseInsensitive = new Dictionary<string, string?>(StringComparer.OrdinalIgnoreCase) { ["METHOD"] = "GET" };
Check(guard.Project(caseInsensitive).Count == 0, "caller comparator");
var big = new Dictionary<string, string?>();
for (var i = 0; i < 128; i++) big.Add("key" + i, "test");
Check(guard.Project(big).Count == 0, "128 input fields");
big.Add("method", "GET");
Rejects(() => guard.Project(big), "input bound");
Rejects(() => guard.Project(null!), "null input");
Rejects(() => FieldRule.OneOf("GET", "GET"), "duplicate policy literal");
Rejects(() => FieldRule.OneOf("bad\nvalue"), "unsafe policy literal");
Rejects(() => FieldRule.Integer(-1, 1), "negative minimum");
Rejects(() => FieldRule.Integer(2, 1), "inverted range");
Rejects(() => new DataGuard(new Dictionary<string, FieldRule>()), "empty policy");
Rejects(() => new DataGuard(new Dictionary<string, FieldRule> { ["bad key"] = FieldRule.OneOf("GET") }), "bad key");
var oversizedPolicy = new Dictionary<string, FieldRule>();
for (var i = 0; i < 33; i++) oversizedPolicy.Add("k" + i, FieldRule.OneOf("GET"));
Rejects(() => new DataGuard(oversizedPolicy), "policy bound");
var literals = new[] { "GET" };
var copyGuard = new DataGuard(new Dictionary<string, FieldRule> { ["method"] = FieldRule.OneOf(literals) });
literals[0] = "POST";
Check(copyGuard.Project(new Dictionary<string, string?> { ["method"] = "POST" }).Count == 0, "defensive literal copy");
try
{
    ((IDictionary<string, string>)guard.Project(new Dictionary<string, string?> { ["method"] = "GET" })).Add("secret", "test");
    throw new InvalidOperationException("immutable result");
}
catch (NotSupportedException) { }
Console.WriteLine($"PASS: {count} shared cases and 13 additional checks");
