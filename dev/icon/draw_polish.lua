-- Polished icon sprites (2026-12-23, the user: "Just use the original but polish it more"): the creeper at twice the detail,
-- symmetric, for the zoomed-in hold (16 x 52: head 16, body 24, feet 12), and its hiss flash.
dofile("/home/emppu/Projects/Minecraft Datapacks/.claude/skills/pack-icon-animation/assets/pixel_art.lua")
local OUT = "/home/emppu/Projects/Minecraft Datapacks/mods/FarOut/dev/icon/sprites/"
local G = { "#123A1C", "#1F6B2C", "#2F9440", "#48BC4C", "#72DB60", "#AEF58C" }
local FACE = { "55665565", "56655445", "55445554", "54455545", "45kkkk55", "54kkkk45", "55kkkk54", "44kkkk45",
  "454554kk", "545445kk", "4554kkkk", "5445kkkk", "4544kkkk", "3454kkkk", "4345kk44", "3434kk33" }
local SKIN = { "55665565", "56554455", "45544554", "54455545", "45545455", "54454545", "45545454", "44554545",
  "54544554", "45445445", "44554544", "54445454", "45344545", "34454354", "43443445", "33434334" }
local function down(s, n) return (s:gsub("%d", function(c) return tostring(math.max(1, tonumber(c) - n)) end)) end
local rows = {}
for _, r in ipairs(FACE) do rows[#rows + 1] = r end
for i = 1, 24 do rows[#rows + 1] = down(SKIN[(i + 2) % 16 + 1], i <= 2 and 2 or (i <= 4 and 1 or 0)) end
for i = 1, 12 do rows[#rows + 1] = down(SKIN[(i + 4) % 16 + 1], i > 10 and 2 or 1):sub(1, 7) .. "1" end
local px = {}
for y, r in ipairs(rows) do
  local full = r .. r:reverse()
  for x = 1, 16 do
    local c = full:sub(x, x)
    -- a dark rim of its own hue on both sides, so it stands off the grass
    px[PA.key(x - 1, y - 1)] = c == "k" and "#0A1410" or ((x == 1 or x == 16) and G[2] or (y == 1 and G[6]) or G[tonumber(c)])
  end
end
PA.save_pixels(OUT .. "creeper_hd", 16, 52, px)
PA.whiten(OUT .. "creeper_hd.aseprite", OUT .. "creeper_hd_flash", 0.72)
