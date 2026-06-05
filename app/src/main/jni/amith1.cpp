#include <list>
#include <vector>
#include <string.h>
#include <string>
#include <pthread.h>
#include <cstring>
#include <jni.h>
#include <unistd.h>
#include <fstream>
#include <iostream>
#include <dlfcn.h>
#include <stdint.h>
#include <stdbool.h>
#include <stdio.h>
#include <map>
#include <chrono>
#include <sys/mman.h>
#include "Tools/Includes/Logger.h"
#include "Tools/Includes/obfuscate.h"
#include "Tools/Includes/Utils.h"
#include "Tools/SOCKET/Server.h"
#include "Tools/KittyMemory/KittyInclude.hpp"
#include "Hack/Memory.h"
#include "Hack/class.h"
#include "Tools/Includes/Macros.h"
#include "dobby.h"
#include "Tools/Canvas/Color.hpp"
#include <AutoUpdate/Il2Cppp.h>
#include "Unity/Unity.h"
#define targetLibName OBFUSCATE("libil2cpp.so")
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, "TERMINALX999", __VA_ARGS__)
#pragma once

struct {
    bool autoswitch = false;
    bool teledifender =false;
    bool speedrun = false;
    bool Aimkilltpv2 = false;
    bool ghoston = false;
    bool flyhack = false;
    bool flyX80 = false;
    bool teleportAnywhere = false;
    bool flyhackop = false;
    bool mapateleport =false;
    bool Aimkillrotate = false;
    bool Aimkilltp = false;
    bool autofire = false;
    bool downplayer = false;
    bool downaimkill = false;
    bool spoofname = false;
    bool flyinit = false;
    bool godweapon =false;
    bool Aimkill = false;
    bool Aimkill360 = false;
    bool aimbotbody = false;
    bool ultraswitch = false;
    float aimbotFOV = 360.0f;
    bool enableESP = false;
    bool highjump = false;
    bool doublegun = false;
    bool speedHack = false;
    bool autojump = false;
    bool downkillv2 = false;
    bool speedhackjoy = false;
    bool ghostHack = false;
    bool resetguest = false;
    bool wallHack = false;
    bool medikitrun = false;
    bool autoteleport = false;
    bool telehack = false;
    bool aimbody = false;
    bool fastswitch = false;
    bool NoBulletTracking = false;
    bool smartmove = false;
    bool PullEnemyV2Enabled = false;
    bool autorevive = false;
    bool autoexecute = false;
    bool Aimkillsend = false;
} MasterBool;

int g_screenWidth, g_screenHeight;
ElfScanner g_il2cppELF;

enum Mode {
    InitMode = 1,
    HackMode = 2,
    StopMode = 98,
    EspMode = 99,
};

struct Request {
    int Mode;
    bool boolean;
    int value;
    int ScreenWidth;
    int ScreenHeight;
};

#define maxplayerCount 60
struct PlayerData {
    Vector3 headPosition;
    Vector3 bottomPlayerPosition;
    float health;
    char name[2000];
    bool isDieing;
    bool isBot;
    bool isInVehicle;
    float distance;
};

struct Response {
    bool Success;
    int PlayerCount;
    PlayerData Players[maxplayerCount];
    int matchAlive;           // 1 = in match, 0 = not
    int remainingTimeSeconds; // 190..0 when in match, -1 when not
};

uintptr_t getLibBase(const char* libName) {
    uintptr_t base = 0;
    FILE* fp = fopen("/proc/self/maps", "rt");
    if (!fp) return 0;
    char line[512];
    while (fgets(line, sizeof(line), fp)) {
        if (strstr(line, libName)) {
            base = strtoul(line, NULL, 16);
            break;
        }
    }
    fclose(fp);
    return base;
}

std::string getPackageName() {
    char pkg[256] = {0};
    FILE *fp = fopen("/proc/self/cmdline", "r");
    if (fp) {
        fgets(pkg, sizeof(pkg), fp);
        fclose(fp);
    }
    return std::string(pkg);
}

SocketServer server;
int InitServer() {
    if (!server.Create()) return -1;
    if (!server.Bind()) return -1;
    if (!server.Listen()) return -1;
    return 0;
}


#define _GameFacade (uintptr_t) Il2CppGetClassType(OBFUSCATE("Assembly-CSharp.dll"), OBFUSCATE("COW"), OBFUSCATE("GameFacade"))

#define _MatchGame (uintptr_t) Il2CppGetFieldOffset(OBFUSCATE("Assembly-CSharp.dll"), OBFUSCATE("COW"), OBFUSCATE("GameFacade"), OBFUSCATE("CurrentMatchGame"))
#define _Match (uintptr_t) Il2CppGetFieldOffset(OBFUSCATE("Assembly-CSharp.dll"), OBFUSCATE("COW"), OBFUSCATE("MatchGame"), OBFUSCATE("m_Match"))
#define _MatchState (uintptr_t) Il2CppGetFieldOffset(OBFUSCATE("Assembly-CSharp.dll"), OBFUSCATE("COW.GamePlay"), OBFUSCATE("NFJPHMKKEBF"), OBFUSCATE("ILGECLEFCCO"))
#define _DicPlayer (uintptr_t) Il2CppGetFieldOffset(OBFUSCATE("Assembly-CSharp.dll"), OBFUSCATE("COW.GamePlay"), OBFUSCATE("NFJPHMKKEBF"), OBFUSCATE("HOOCHDLKOOG"))
#define _HeadTF (uintptr_t) Il2CppGetFieldOffset(OBFUSCATE("Assembly-CSharp.dll"), OBFUSCATE("COW.GamePlay"), OBFUSCATE("Player"), OBFUSCATE("OLCJOGDHJJJ"))
#define _RootTF (uintptr_t) Il2CppGetFieldOffset(OBFUSCATE("Assembly-CSharp.dll"), OBFUSCATE("COW.GamePlay"), OBFUSCATE("Player"), OBFUSCATE("MPJBGDJJJMJ"))
#define _OriginalName (uintptr_t) Il2CppGetFieldOffset(OBFUSCATE("Assembly-CSharp.dll"), OBFUSCATE("COW.GamePlay"), OBFUSCATE("Player"), OBFUSCATE("OriginalNickName"))
#define _HitObjectInfoWp (uintptr_t) Il2CppGetFieldOffset(OBFUSCATE("Assembly-CSharp.dll"), OBFUSCATE("COW.GamePlay"), OBFUSCATE("Player"), OBFUSCATE("GEGFCFDGGGP"))
#define _NickName (uintptr_t) Il2CppGetFieldOffset(OBFUSCATE("Assembly-CSharp.dll"), OBFUSCATE("COW.GamePlay"), OBFUSCATE("Player"), OBFUSCATE("OIAJCBLDHKP"))
#define _FastSwitch (uintptr_t) Il2CppGetFieldOffset(OBFUSCATE("Assembly-CSharp.dll"), OBFUSCATE("COW.GamePlay"), OBFUSCATE("Player"), OBFUSCATE("MNDBDFDOLNL"))
#define _UiScene (uintptr_t) Il2CppGetFieldOffset(OBFUSCATE("Assembly-CSharp.dll"), OBFUSCATE("GCommon"), OBFUSCATE("BaseGame"), OBFUSCATE("m_UIScene"))
#define _UiMapCtrl (uintptr_t) Il2CppGetFieldOffset(OBFUSCATE("Assembly-CSharp.dll"), OBFUSCATE("COW"), OBFUSCATE("UIInGameScene"), OBFUSCATE("m_BigMapCtrl"))
#define _MapContectCtrl (uintptr_t) Il2CppGetFieldOffset(OBFUSCATE("Assembly-CSharp.dll"), OBFUSCATE("COW"), OBFUSCATE("UIMapBaseController"), OBFUSCATE("m_MapContentCtrl"))
#define _LocalMarkCtrl (uintptr_t) Il2CppGetFieldOffset(OBFUSCATE("Assembly-CSharp.dll"), OBFUSCATE("COW"), OBFUSCATE("UIMapContentController"), OBFUSCATE("m_LocalMapMarkController"))
#define _LocalMarkPos (uintptr_t) Il2CppGetFieldOffset(OBFUSCATE("Assembly-CSharp.dll"), OBFUSCATE("COW"), OBFUSCATE("UIHudPlayerMarkController"), OBFUSCATE("m_pos"))
#define _PhysxData (uintptr_t) Il2CppGetFieldOffset(OBFUSCATE("Assembly-CSharp.dll"), OBFUSCATE("COW.GamePlay"), OBFUSCATE("Player"), OBFUSCATE("IBHJOIGFAEH"))
#define _LocalMarkCtrl (uintptr_t) Il2CppGetFieldOffset(OBFUSCATE("Assembly-CSharp.dll"), OBFUSCATE("COW"), OBFUSCATE("UIMapContentController"), OBFUSCATE("m_LocalMapMarkController"))
#define _LocalMarkPos (uintptr_t) Il2CppGetFieldOffset(OBFUSCATE("Assembly-CSharp.dll"), OBFUSCATE("COW"), OBFUSCATE("UIHudPlayerMarkController"), OBFUSCATE("m_pos"))
#define Sync_PlayerId (uintptr_t) Il2CppGetFieldOffset(OBFUSCATE("Assembly-CSharp.dll"), OBFUSCATE("message"), OBFUSCATE("JLMEBGKMNIL"), OBFUSCATE("IHAAMHPPLMG"))
#define Sync_DGLCOGJJFMI (uintptr_t) Il2CppGetFieldOffset(OBFUSCATE("Assembly-CSharp.dll"), OBFUSCATE("message"), OBFUSCATE("JLMEBGKMNIL"), OBFUSCATE("DGLCOGJJFMI"))
#define Item_UniqueId (uintptr_t) Il2CppGetFieldOffset(OBFUSCATE("Assembly-CSharp.dll"), OBFUSCATE("COW.GamePlay"), OBFUSCATE("KOGBJLFDJHC"), OBFUSCATE("JDPDFBINIJE"))

#define Hit_GameObject (uintptr_t) Il2CppGetFieldOffset(OBFUSCATE("Assembly-CSharp.dll"), OBFUSCATE("COW.GamePlay"), OBFUSCATE("MADMMIICBNN"), OBFUSCATE("JMKMBNIBFNA"))
#define Hit_HeadCollider (uintptr_t) Il2CppGetFieldOffset(OBFUSCATE("Assembly-CSharp.dll"), OBFUSCATE("COW.GamePlay"), OBFUSCATE("MADMMIICBNN"), OBFUSCATE("GHACJPMCEDK"))
#define Hit_Ignore (uintptr_t) Il2CppGetFieldOffset(OBFUSCATE("Assembly-CSharp.dll"), OBFUSCATE("COW.GamePlay"), OBFUSCATE("MADMMIICBNN"), OBFUSCATE("AAABMPKNDBH"))
#define Hit_SpecialHitType (uintptr_t) Il2CppGetFieldOffset(OBFUSCATE("Assembly-CSharp.dll"), OBFUSCATE("COW.GamePlay"), OBFUSCATE("MADMMIICBNN"), OBFUSCATE("ACAKHEABPEJ"))
#define Hit_HitLoc (uintptr_t) Il2CppGetFieldOffset(OBFUSCATE("Assembly-CSharp.dll"), OBFUSCATE("COW.GamePlay"), OBFUSCATE("MADMMIICBNN"), OBFUSCATE("GAMMEIDKJHK"))
#define Hit_Normal (uintptr_t) Il2CppGetFieldOffset(OBFUSCATE("Assembly-CSharp.dll"), OBFUSCATE("COW.GamePlay"), OBFUSCATE("MADMMIICBNN"), OBFUSCATE("JNLGFLFLBHO"))
#define Hit_RayDir (uintptr_t) Il2CppGetFieldOffset(OBFUSCATE("Assembly-CSharp.dll"), OBFUSCATE("COW.GamePlay"), OBFUSCATE("MADMMIICBNN"), OBFUSCATE("NHKKHPLFMNG"))
#define Hit_StartPos (uintptr_t) Il2CppGetFieldOffset(OBFUSCATE("Assembly-CSharp.dll"), OBFUSCATE("COW.GamePlay"), OBFUSCATE("MADMMIICBNN"), OBFUSCATE("BOGOIAMJFDN"))
#define Hit_OrgStrtPos (uintptr_t) Il2CppGetFieldOffset(OBFUSCATE("Assembly-CSharp.dll"), OBFUSCATE("COW.GamePlay"), OBFUSCATE("MADMMIICBNN"), OBFUSCATE("BEMPDPJNILA"))
#define Hit_Part (uintptr_t) Il2CppGetFieldOffset(OBFUSCATE("Assembly-CSharp.dll"), OBFUSCATE("COW.GamePlay"), OBFUSCATE("MADMMIICBNN"), OBFUSCATE("OJKBBAOPPIN"))

#define Dmg_BaseDamage (uintptr_t) Il2CppGetFieldOffset(OBFUSCATE("Assembly-CSharp.dll"), OBFUSCATE("COW.GamePlay"), OBFUSCATE("ELMGJKHIIAA"), OBFUSCATE("DBLBLKADCNP"))
#define Dmg_ColliderType (uintptr_t) Il2CppGetFieldOffset(OBFUSCATE("Assembly-CSharp.dll"), OBFUSCATE("COW.GamePlay"), OBFUSCATE("ELMGJKHIIAA"), OBFUSCATE("KENBMOOEHBG"))
#define Dmg_PlayerID (uintptr_t) Il2CppGetFieldOffset(OBFUSCATE("Assembly-CSharp.dll"), OBFUSCATE("COW.GamePlay"), OBFUSCATE("ELMGJKHIIAA"), OBFUSCATE("DHGCIEKPBFA"))
#define Dmg_WeaponOnHand (uintptr_t) Il2CppGetFieldOffset(OBFUSCATE("Assembly-CSharp.dll"), OBFUSCATE("COW.GamePlay"), OBFUSCATE("ELMGJKHIIAA"), OBFUSCATE("GPBDEDFKJNA"))
#define Dmg_FirePos (uintptr_t) Il2CppGetFieldOffset(OBFUSCATE("Assembly-CSharp.dll"), OBFUSCATE("COW.GamePlay"), OBFUSCATE("ELMGJKHIIAA"), OBFUSCATE("CNEICNJFGLM"))
#define Dmg_HitPos (uintptr_t) Il2CppGetFieldOffset(OBFUSCATE("Assembly-CSharp.dll"), OBFUSCATE("COW.GamePlay"), OBFUSCATE("ELMGJKHIIAA"), OBFUSCATE("HECJHKEDFEB"))
#define Dmg_WeaponDataId (uintptr_t) Il2CppGetFieldOffset(OBFUSCATE("Assembly-CSharp.dll"), OBFUSCATE("COW.GamePlay"), OBFUSCATE("ELMGJKHIIAA"), OBFUSCATE("PIAMIOFEBKF"))


#define offset_GhostHack (uintptr_t) Il2CppGetMethodOffset(OBFUSCATE("Assembly-CSharp.dll"), OBFUSCATE("COW.GamePlay"), OBFUSCATE("EGKODKEJIAD"), OBFUSCATE("BNFAGNBHHIF"), 1)
#define offset_HideDmg (uintptr_t) Il2CppGetMethodOffset(OBFUSCATE("Assembly-CSharp.dll"), OBFUSCATE("COW"), OBFUSCATE("UIModelMatch"), OBFUSCATE("get_HideClientDamageShow"),0)
#define offset_LCLHHHKFCFP (uintptr_t) Il2CppGetMethodOffset(OBFUSCATE("Assembly-CSharp.dll"), OBFUSCATE("COW.GamePlay"), OBFUSCATE("GPBDEDFKJNA"), OBFUSCATE("LCLHHHKFCFP"),4)
#define offset_Player_TakeDamage (uintptr_t) Il2CppGetMethodOffset(OBFUSCATE("Assembly-CSharp.dll"), OBFUSCATE("COW.GamePlay"), OBFUSCATE("PlayerNetwork"), OBFUSCATE("TakeDamage"),9)
#define offset_SetStartDamage (uintptr_t) Il2CppGetMethodOffset(OBFUSCATE("Assembly-CSharp.dll"), OBFUSCATE("COW.GamePlay"), OBFUSCATE("GPBDEDFKJNA"), OBFUSCATE("BLAGCMCGEJG"),1)
#define offset_DamageS2C (uintptr_t) Il2CppGetMethodOffset(OBFUSCATE("Assembly-CSharp.dll"), OBFUSCATE("COW.GamePlay"), OBFUSCATE("PhyXShield"), OBFUSCATE("PNGAJBCPDNJ"),0)
#define offset_HighJump (uintptr_t) Il2CppGetMethodOffset(OBFUSCATE("Assembly-CSharp.dll"), OBFUSCATE("message"), OBFUSCATE("LLOABGDLMGK"), OBFUSCATE("IBJEJADAJMN"),1)

#define offset_RequestExecuteTar (uintptr_t) Il2CppCreateClassInstance(OBFUSCATE("Assembly-CSharp.dll"), OBFUSCATE("message"), OBFUSCATE("CEEAGMKELFD"))
#define offset_RequestRescureTar (uintptr_t) Il2CppCreateClassInstance(OBFUSCATE("Assembly-CSharp.dll"), OBFUSCATE("message"), OBFUSCATE("EMOBCDJEOLN"))
#define offset_DamageInfo (uintptr_t) Il2CppCreateClassInstance(OBFUSCATE("Assembly-CSharp.dll"), OBFUSCATE("COW.GamePlay"), OBFUSCATE("ELMGJKHIIAA"))
#define offset_WeaponDynamicInfo (uintptr_t) Il2CppCreateClassInstance(OBFUSCATE("Assembly-CSharp.dll"), OBFUSCATE("COW.GamePlay"), OBFUSCATE("MKFEKBKJCKE"))


void SpoofName() {
    auto player = Current_Local_Player();
    if (!player) return;
    monoString** namePtr = (monoString**)((uintptr_t)player + _NickName);
    static monoString* cachedSpoofName = nullptr;
    std::string base = "[b][A855F7]KUXL X A4HX [ffffff][B][C]";

    if (!cachedSpoofName) {
        cachedSpoofName = reinterpret_cast<monoString*>(Il2CppString::Create(base.c_str()));
    }
    if (cachedSpoofName && *namePtr != cachedSpoofName) {
        *namePtr = cachedSpoofName;
    }
}


std::vector<void*> GetEntities(void* currentGame) {
    std::vector<void *> entityList;
    if (!currentGame) return entityList;
    uintptr_t entityDictionary = *(uintptr_t *) ((uintptr_t) currentGame + _DicPlayer);
    if (!entityDictionary) return entityList;
    bool newLayout = false;

    uintptr_t entries = *(uintptr_t *) (entityDictionary + 0xC);
    int count = *(int *) (entityDictionary + 0x10);
    if (entries && count > 0 && count < 10000)
        newLayout = true;

    if (newLayout) {
        for (int i = 0; i < count; i++) {
            void *entity = *(void **) (entries + (i * 0x28) + 0x30);
            if (!entity) continue;

            entityList.push_back(entity);
        }
    } else {
        auto *MonoPlayer = *(System_Collections_Generic_Dictionary_IHAAMHPPLMG__Player__o * *)((uint64_t) currentGame + _DicPlayer);
        if (MonoPlayer != nullptr) {
            COW_GamePlay_Player_array *players = MonoPlayer->valueSlots;
            if (players != nullptr) {
                int Counts = players->max_length;
                if (Counts > 0 && Counts < 500) {
                    for (int i = 0; i < Counts; ++i) {
                        entityList.push_back(players->m_Items[i]);
                    }
                }
            }
        }
    }
    return entityList;
}
#include <algorithm>

void NewEspForUnity31(Response &response) {
    response.matchAlive = 0;
    response.remainingTimeSeconds = -1;
    static time_t s_matchTimerStart = 0;
    const int MATCH_TIMER_SECONDS = 185; // 3 min 5 sec

    void *MatchGame = *(void **) ((uint64_t) _GameFacade + _StaticClass);
    if (!MatchGame) return;

    void *ClassMatchGame = *(void **) ((uint64_t) MatchGame + _MatchGame);
    if (!ClassMatchGame) return;

    void *current_match = *(void **) ((uint64_t) ClassMatchGame + _Match);
    if (!current_match) return;

    auto matchStatus = *(uint32_t *) ((uint64_t) current_match + _MatchState);

    if (matchStatus == 1) {
        if (s_matchTimerStart == 0)
            s_matchTimerStart = time(nullptr);
        int rem = MATCH_TIMER_SECONDS - (int)(time(nullptr) - s_matchTimerStart);
        if (rem < 0) rem = 0;
        response.matchAlive = 1;
        response.remainingTimeSeconds = rem;
    } else {
        s_matchTimerStart = 0;
        return;
    }

    if (!MasterBool.enableESP) return;

    void *CurrentLocalPlayer = Current_Local_Player();
    if (!CurrentLocalPlayer) return;

    auto players = GetEntities(current_match);
    for (auto player: players) {
        if (!player) continue;

        if (player == CurrentLocalPlayer) continue;

        if (IsLocalTeammate(player)) continue;

        int hp = GetHp(player);
        if (hp <= 0) continue;

        void *HeadTF = TransformNode(*(void **) ((uintptr_t) player + _HeadTF));
        void *RootTF = TransformNode(*(void **) ((uintptr_t) player + _RootTF));
        void *LocalHeadTF = TransformNode(*(void **) ((uintptr_t) CurrentLocalPlayer + _HeadTF));

        if (!HeadTF || !RootTF || !LocalHeadTF) continue;

        Vector3 headPos = Transform_INTERNAL_GetPosition(HeadTF);
        Vector3 rootPos = Transform_INTERNAL_GetPosition(RootTF);
        Vector3 localHeadPos = Transform_INTERNAL_GetPosition(LocalHeadTF);

        Vector3 screenHead = WorldToScreenPoint(headPos);
        Vector3 screenRoot = WorldToScreenPoint(rootPos);

        bool isDieing = IsDieing(player);
        float distance = Vector3::Distance(localHeadPos, headPos);
        monoString *Nick = *(monoString **) ((uint64_t) player + _OriginalName);

        if (response.PlayerCount >= maxplayerCount) break;
        PlayerData *data = &response.Players[response.PlayerCount];

        if (data) {
            data->headPosition = screenHead;
            data->bottomPlayerPosition = screenRoot;
            data->distance = distance;
            data->isDieing = isDieing;
            data->health = hp;
            if (Nick->toChars() != NULL) {
                strcpy(data->name,Nick->toChars());
            }
        }
        SpoofName();
        response.PlayerCount++;
    }
}

void unlockMemory(uintptr_t address) {
    uintptr_t pageStart = address & ~(getpagesize() - 1);
    mprotect((void*)pageStart, getpagesize(), PROT_READ | PROT_WRITE | PROT_EXEC);
}

static float GetRandomTapInterval1() {
    static bool seeded = false;
    if (!seeded) {
        srand((unsigned int)(get_realtimeSinceStartup() * 1000));
        seeded = true;
    }
    float baseInterval = 0.053f;
    float randomOffset = ((rand() % 17) - 8) / 1000.0f;
    float interval = baseInterval + randomOffset;
    if (interval < 0.045f) interval = 0.045f;
    if (interval > 0.061f) interval = 0.061f;
    return interval;
}

struct JumpTapperState {
    void* auxJumpController;
    float lastTapTime;
    bool isButtonDown;
    float tapInterval;
    bool isActive;

    JumpTapperState() {
        auxJumpController = nullptr;
        lastTapTime = 0.0f;
        isButtonDown = false;
        tapInterval = 0.05f;
        isActive = false;
    }
};

static JumpTapperState jumpTapState;
static void InitializeJumpTapper() {
    if (jumpTapState.isActive) return;

    jumpTapState.auxJumpController = GetJumpsex();
    if (!jumpTapState.auxJumpController) return;

    jumpTapState.lastTapTime = get_realtimeSinceStartup();
    jumpTapState.isButtonDown = false;
    jumpTapState.tapInterval = GetRandomTapInterval1();
    jumpTapState.isActive = true;
}

static void TickJumpTapper() {
    if (!jumpTapState.isActive) return;

    if (!jumpTapState.auxJumpController) {
        jumpTapState.auxJumpController = GetJumpsex();
        if (!jumpTapState.auxJumpController) return;
    }
    float currentTime = get_realtimeSinceStartup();
    float elapsed = currentTime - jumpTapState.lastTapTime;
    if (elapsed >= jumpTapState.tapInterval) {
        if (jumpTapState.isButtonDown) {
            JumpButton_OnBtnUp(jumpTapState.auxJumpController);
            jumpTapState.isButtonDown = false;
            jumpTapState.tapInterval = GetRandomTapInterval1();
        } else {
            JumpButton_OnBtnDown(jumpTapState.auxJumpController);
            jumpTapState.isButtonDown = true;
            jumpTapState.tapInterval = 0.005f;
        }
        jumpTapState.lastTapTime = currentTime;
    }
}

static void StopJumpTapper() {
    if (!jumpTapState.isActive)
        return;

    if (jumpTapState.auxJumpController) {
        JumpButton_OnBtnUp(jumpTapState.auxJumpController);
    }
    jumpTapState.isButtonDown = false;
    jumpTapState.isActive = false;
    jumpTapState.tapInterval = 0.05f;
    jumpTapState.lastTapTime = get_realtimeSinceStartup();
    jumpTapState.auxJumpController = nullptr;
}
void AutoJumpLoop() {
    if (MasterBool.autojump) {
        InitializeJumpTapper();
        TickJumpTapper();
    }
    else
    {
        StopJumpTapper();
    }
}

MemoryPatch patchFunction;
bool ghostPatchInit = false;
void ghoston() {
    uintptr_t targetAddress = offset_GhostHack;
    unlockMemory(targetAddress);
    if (!ghostPatchInit) {
        patchFunction = MemoryPatch::createWithHex(targetAddress,"00 00 A0 E3 1E FF 2F E1");
        ghostPatchInit = true;
    }
    patchFunction.Modify();
}
void ghostoff() {
    if (patchFunction.isValid()) {
        patchFunction.Restore();
    }
}

void EnableGhostHack(){
    if(MasterBool.enableESP) {
        if (MasterBool.Aimkilltpv2) {
            ghoston();
        } else {
            ghostoff();
        }
    }
}

void FlyInitializer() {
    void *enemyRoot = *(void **) ((uintptr_t) Current_Local_Player() + _PhysxData);
    void *enemyRootv = *(void **) ((uintptr_t) enemyRoot + 0xC);
    int32_t pos = *(int32_t * )((uintptr_t) enemyRootv + 0x8);
    if (pos != 1) {
        *(int32_t * )((uintptr_t) enemyRootv + 0x8) = 1;
    }
}

void FlyInitializerV() {
    void *enemyRoot = *(void **) ((uintptr_t) Current_Local_Player() + _PhysxData);
    void *enemyRootv = *(void **) ((uintptr_t) enemyRoot + 0xC);
    int32_t pos = *(int32_t * )((uintptr_t) enemyRootv + 0x8);
    if (pos == 1) {
        *(int32_t * )((uintptr_t) enemyRootv + 0x8) = 0;
    }
}

void allfunction() {
    if (MasterBool.enableESP) {
        if (MasterBool.downaimkill) {
            MasterBool.downplayer = true;
            MasterBool.flyhack = true;

        } else {
            MasterBool.downplayer = false;
            MasterBool.flyhack = false;
        }
    }
}
void *CreateServer(void *) {
    if (InitServer() == 0) {
        while(true) {
            if (server.Accept()) {
                Request request{};
                while (server.receive((void*)&request) > 0) {
                    Response response{};
                    //EnableGhostHack();
                    //allfunction();
                    AutoJumpLoop();
                    if (request.Mode == Mode::InitMode) {
                        response.Success = true;
                    } else if (request.Mode == Mode::EspMode) {
                        g_screenWidth = request.ScreenWidth;
                        g_screenHeight = request.ScreenHeight;
                        response.Success = true;
                        NewEspForUnity31(response);
                    } else if (request.Mode == 3) {
                        MasterBool.enableESP = request.boolean;
                        response.Success = true;
                    } else if (request.Mode == 109) {
                        MasterBool.speedHack = request.boolean;
                        response.Success = true;
                    } else if (request.Mode == 565789) {
                        MasterBool.flyinit = request.boolean;
                        response.Success = true;
                    } else if (request.Mode == 5657) {
                        MasterBool.flyhackop = request.boolean;
                        response.Success = true;
                    } else if (request.Mode == 56578) {
                        MasterBool.mapateleport = request.boolean;
                        response.Success = true;
                    }
                    else if (request.Mode == 5657899) {
                        MasterBool.autoteleport = request.boolean;
                        response.Success = true;
                    }
                    else if (request.Mode == 889) {
                        MasterBool.NoBulletTracking = request.boolean;
                        response.Success = true;
                    } else if (request.Mode == 100) {
                        MasterBool.Aimkill = request.boolean;
                        response.Success = true;
                    } else if (request.Mode == 1044) {
                        MasterBool.Aimkillsend = request.boolean;
                        response.Success = true;
                    }
                    else if (request.Mode == 104) {
                        MasterBool.aimbotFOV = request.value;
                        response.Success = true;
                    } else if (request.Mode == 1055) {
                        MasterBool.Aimkill360 = request.boolean;
                        response.Success = true;
                    } else if(request.Mode == 108) {
                        MasterBool.aimbotbody = request.boolean;
                        response.Success = true;
                    }else if(request.Mode == 7865) {
                        MasterBool.autojump = request.boolean;
                        response.Success = true;
                    } else if(request.Mode == 40004) {
                        MasterBool.fastswitch = request.boolean;
                        response.Success = true;
                    } else if(request.Mode == 12) {
                        MasterBool.resetguest = request.boolean;
                        response.Success = true;
                    } else if(request.Mode == 13) {
                        MasterBool.medikitrun = request.boolean;
                        response.Success = true;
                    } else if(request.Mode == 15) {
                        MasterBool.speedhackjoy = request.boolean;
                        response.Success = true;
                    } else if(request.Mode == 56) {
                        MasterBool.spoofname = request.boolean;
                        response.Success = true;
                    } else if(request.Mode == 166) {
                        MasterBool.wallHack = request.boolean;
                        response.Success = true;
                    } else if(request.Mode == 19) {
                        MasterBool.telehack = request.boolean;
                        response.Success = true;
                    } else if(request.Mode == 21) {
                        MasterBool.aimbody = request.boolean;
                        response.Success = true;
                    } else if(request.Mode == 500) {
                        MasterBool.Aimkilltp = request.boolean;
                        response.Success = true;
                    } else if(request.Mode == 501) {
                        MasterBool.Aimkilltpv2 = request.boolean;
                        response.Success = true;
                    } else if(request.Mode == 502) {
                        MasterBool.Aimkillrotate = request.boolean;
                        response.Success = true;
                    } else if(request.Mode == 504) {
                        MasterBool.downaimkill = request.boolean;
                        response.Success = true;
                    } else if(request.Mode == 505) {
                        MasterBool.autoswitch = request.boolean;
                        response.Success = true;
                    }
                    else if(request.Mode == 34834) {
                        MasterBool.teledifender = request.boolean;
                        response.Success = true;
                    }
                    else if(request.Mode == 23294) {
                        MasterBool.godweapon = request.boolean;
                        response.Success = true;
                    }
                    else if(request.Mode == 7896) {
                        MasterBool.autorevive = request.boolean;
                        response.Success = true;
                    }
                    else if(request.Mode == 7898) {
                        MasterBool.autoexecute = request.boolean;
                        response.Success = true;
                    }
                    else if(request.Mode == 507) {
                        MasterBool.speedrun = request.boolean;
                        response.Success = true;
                    }
                    else if(request.Mode == 7001) {
                        MasterBool.autofire = request.boolean;
                        response.Success = true;
                    }
                    else if(request.Mode == 149) {
                        MasterBool.ghoston = request.boolean;
                        response.Success = true;
                    }
                    else if(request.Mode == 7002) {
                        MasterBool.smartmove = request.boolean;
                        response.Success = true;
                    }
                    else if(request.Mode == 5194) {
                        MasterBool.flyX80 = request.boolean;
                        // Keep physics state synced for stable hover behavior.
                        MasterBool.flyhackop = request.boolean;
                        if (request.boolean) {
                            MasterBool.flyhack = false;
                        }
                        response.Success = true;
                    }
                    else if(request.Mode == 5198) {
                        MasterBool.teleportAnywhere = request.boolean;
                        response.Success = true;
                    }
                    server.send((void*)& response, sizeof(response));
                }
            }
        }
    }
    return NULL;
}

Vector3 cSubtract(Vector3 src, Vector3 dst) {
    Vector3 diff;
    diff.X = src.X - dst.X; diff.Y = src.Y - dst.Y; diff.Z = src.Z - dst.Z;
    return diff;
}

float cMagnitude(Vector3 vec) {
    return sqrtf(vec.X*vec.X + vec.Y*vec.Y + vec.Z*vec.Z);
}

float Vector3Distance(const Vector3& a, const Vector3& b) {
    float dx = a.X - b.X; float dy = a.Y - b.Y; float dz = a.Z - b.Z;
    return sqrtf(dx * dx + dy * dy + dz * dz);
}

void* GetEnemyInsideScreen()
{
    void* closestEnemy = nullptr;
    float closestDistSq = FLT_MAX;

    if (!_GameFacade) return nullptr;

    void* MatchGame = *(void**)((uint64_t)_GameFacade + _StaticClass);
    if (!MatchGame) return nullptr;

    void* ClassMatchGame = *(void**)((uint64_t)MatchGame + _MatchGame);
    if (!ClassMatchGame) return nullptr;

    void* current_match = *(void**)((uint64_t)ClassMatchGame + _Match);
    if (!current_match) return nullptr;

    if (*(uint32_t*)((uint64_t)current_match + _MatchState) != 1)
        return nullptr;

    void* LocalPlayer = Current_Local_Player();
    if (!LocalPlayer) return nullptr;


    Vector3 screenCenter(
            (float)(g_screenWidth * 0.5f),
            (float)(g_screenHeight * 0.5f),
            0.0f
    );

    auto players = GetEntities(current_match);
    for (auto player: players) {
        void* enemy = player;

        if (!enemy || enemy == LocalPlayer) continue;

        if (IsDieing(enemy)) continue;
        if (IsLocalTeammate(enemy)) continue;
        if (GetHp(enemy) <= 0) continue;

        void* headTF = TransformNode(*(void**)((uint64_t)enemy + _HeadTF));
        if (!headTF) continue;

        Vector3 worldPos = Transform_INTERNAL_GetPosition(headTF);
        Vector3 screenPos = WorldToScreenPoint(worldPos);

        // enemy camera ke aage hona chahiye
        if (screenPos.Z <= 0.01f) continue;

        // screen bounds check
        if (screenPos.X < 0 || screenPos.X > g_screenWidth) continue;
        if (screenPos.Y < 0 || screenPos.Y > g_screenHeight) continue;

        float dx = screenPos.X - screenCenter.X;
        float dy = screenPos.Y - screenCenter.Y;

        float distSq = dx * dx + dy * dy;

        if (distSq < closestDistSq)
        {
            closestDistSq = distSq;
            closestEnemy = enemy;
        }
    }

    return closestEnemy;
}

void *GetKnockedEnemyNearby()
{
    float closestDist = 999999.0f;
    void* targetTeammate = nullptr;

    if (!_GameFacade) return nullptr;

    void* MatchGame = *(void**)((uintptr_t)_GameFacade + _StaticClass);
    if (!MatchGame) return nullptr;

    void* ClassMatchGame = *(void**)((uintptr_t)MatchGame + _MatchGame);
    if (!ClassMatchGame) return nullptr;

    void* current_match = *(void**)((uintptr_t)ClassMatchGame + _Match);
    if (!current_match) return nullptr;

    void* LocalPlayer = Current_Local_Player();
    if (!LocalPlayer) return nullptr;

    Vector3 localPos = Transform_INTERNAL_GetPosition(TransformNode(*(void**)((uintptr_t)LocalPlayer + _HeadTF)));

    auto players = GetEntities(current_match);
    for (auto playerSS: players) {
        void* player = playerSS;

        if (!player || player == LocalPlayer) continue;
        if (IsLocalTeammate(player)) continue;
        if (!IsDieing(player)) continue;
        if (GetHp(player) <= 0) continue;

        void* TargetHead = TransformNode(*(void**)((uintptr_t)player + _HeadTF));
        if (!TargetHead) continue;

        Vector3 targetPos = Transform_INTERNAL_GetPosition(TargetHead);

        float dx = targetPos.X - localPos.X;
        float dy = targetPos.Y - localPos.Y;
        float dz = targetPos.Z - localPos.Z;
        float actualDistance = sqrtf(dx*dx + dy*dy + dz*dz);
        if (actualDistance < 5.0f && actualDistance < closestDist)
        {
            closestDist = actualDistance;
            targetTeammate = player;
        }
    }

    return targetTeammate;
}

void* GetKnockedTeammateNearby()
{
    float closestDist = 1000000.0f;
    void* targetTeammate = nullptr;

    if (!_GameFacade) return nullptr;

    void* MatchGame = *(void**)((uintptr_t)_GameFacade + _StaticClass);
    if (!MatchGame) return nullptr;

    void* ClassMatchGame = *(void**)((uintptr_t)MatchGame + _MatchGame);
    if (!ClassMatchGame) return nullptr;

    void* current_match = *(void**)((uintptr_t)ClassMatchGame + _Match);
    if (!current_match) return nullptr;

    void* LocalPlayer = Current_Local_Player();
    if (!LocalPlayer) return nullptr;

    void* LocalHead = TransformNode(*(void**)((uintptr_t)LocalPlayer + _HeadTF));
    if (!LocalHead) return nullptr;

    Vector3 localPos = Transform_INTERNAL_GetPosition(LocalHead);

    auto players = GetEntities(current_match);
    for (auto playerSS: players) {
        void* player = playerSS;
        if (!player) continue;
        if (player == LocalPlayer) continue;
        // teammate check
        if (!IsLocalTeammate(player)) continue;
        // knocked check
        if (!IsDieing(player)) continue;
        void* head = TransformNode(*(void**)((uintptr_t)player + _HeadTF));
        if (!head) continue;
        Vector3 targetPos = Transform_INTERNAL_GetPosition(head);
        float dx = targetPos.X - localPos.X;
        float dy = targetPos.Y - localPos.Y;
        float dz = targetPos.Z - localPos.Z;
        float dist = sqrtf(dx*dx + dy*dy + dz*dz);
        if (dist < 10.0f && dist < closestDist)
        {
            closestDist = dist;
            targetTeammate = player;
        }
    }

    return targetTeammate;
}

bool (*OriginalFunction)();
bool HookedFunction() {
    return true;
}


void ApplyHook() {
    static bool hookApplied = false;
    if (!hookApplied) {
        void *targetFunction = (void *) offset_HideDmg;
        DobbyHook(targetFunction, (void *) &HookedFunction, (void **) &OriginalFunction);
        hookApplied = true;
    }
}

struct DamageInfo2_o {
    void *klass;
    void *monitor;
    int32_t BaseDamage;
    int32_t HitColliderType;
    monoString* HitColliderName;
    bool isBackArea;
    COW_GamePlay_IHAAMHPPLMG_o Damager;
    void* Weapon;
    int32_t WeaponDataID;
    Vector3 FirePos;
    Vector3 HitPos;
    Vector3 HitNormal;
    uint8_t SpecialHitType;
    bool ForceNoHeadShot;
    int32_t ExtraInfo;
    monoDictionary<uint8_t*, void **> *SpecialHitDic;
};
struct WeaponDynamicInfo2_o {
    void *klass;
    void *monitor;
    float BiteArmor;
    int32_t ContinuousFireDamage;
    int32_t DynamicChangeDamage;
    float DynamicDamageRatioBody;
    float DynamicDamageRatioHead;
    float DynamicDamageRatioLimb;
    float BoostDamage;
    float ShieldDamageRatioWeapon;
    float ShieldDamageRatioBody;
    float ShieldDamageRatioHead;
    float ShieldDamageRatioLimb;
};

monoList<float *> *LCLHHHKFCFP(void *Weapon, void *CAGCICACKCF, void *HFBDJJDICLN, bool LDGHPOPPPNL, DamageInfo2_o *DamageInfo)
{
    return ((monoList<float *> * (*)(void*, void*, void*, bool, DamageInfo2_o*))offset_LCLHHHKFCFP)(Weapon, CAGCICACKCF, HFBDJJDICLN, LDGHPOPPPNL, DamageInfo);
}

int32_t Player_TakeDamage(void *Player, int32_t p_damage, COW_GamePlay_IHAAMHPPLMG_o PlayerID, DamageInfo2_o *DamageInfo, int32_t WeaponDataID, Vector3 FirePos, Vector3 TargetPos, monoList<float *> *CheckParams, void *p_idk1, int32_t p_idk2)
{
    return ((int32_t (*)(void *, int32_t, COW_GamePlay_IHAAMHPPLMG_o, DamageInfo2_o *, int32_t, Vector3, Vector3, monoList<float *> *, void *, uint32_t))offset_Player_TakeDamage)(Player, p_damage, PlayerID, DamageInfo, WeaponDataID, FirePos, TargetPos, CheckParams, p_idk1, p_idk2);
}


#define offset_PJKBDOJLDNN (uintptr_t) Il2CppGetFieldOffset(OBFUSCATE("Assembly-CSharp.dll"), OBFUSCATE("message"), OBFUSCATE("EMOBCDJEOLN"), OBFUSCATE("PJKBDOJLDNN"))
#define offset_GMOHIILGMGM (uintptr_t) Il2CppGetFieldOffset(OBFUSCATE("Assembly-CSharp.dll"), OBFUSCATE("message"), OBFUSCATE("EMOBCDJEOLN"), OBFUSCATE("GMOHIILGMGM"))
void RequestRescureTargetV2(COW_GamePlay_IHAAMHPPLMG_o player)
{
    void *LocalPlayer = Current_Local_Player();
    void *message = (void *)offset_RequestRescureTar;
    if (message) {
        *(uint32_t*)((uint64_t)message + offset_PJKBDOJLDNN) = CFFPIACECIG(player);
        *(int64_t*)((uint64_t)message + offset_GMOHIILGMGM) = 1;
        GameFacade_Send(142, message, 2, 0);
    }
}

void AutoRevive() {
    void *LocalPlayer = Current_Local_Player();
    if(MasterBool.autorevive){
        void *targetTeammate = GetKnockedTeammateNearby();
        if (LocalPlayer != nullptr && targetTeammate != nullptr) {
            RequestRescureTargetV2(GetplayerID(targetTeammate));
        }
    }
}

#define offset_exc_PJKBDOJLDNN (uintptr_t) Il2CppGetFieldOffset(OBFUSCATE("Assembly-CSharp.dll"), OBFUSCATE("message"), OBFUSCATE("CEEAGMKELFD"), OBFUSCATE("PJKBDOJLDNN"))
#define offset_exc_EGAMAMKBENE (uintptr_t) Il2CppGetFieldOffset(OBFUSCATE("Assembly-CSharp.dll"), OBFUSCATE("message"), OBFUSCATE("CEEAGMKELFD"), OBFUSCATE("EGAMAMKBENE"))
void RequestExecuteTargetV2(void *thiss, COW_GamePlay_IHAAMHPPLMG_o targetID)
{
    void *message = (void *)offset_RequestExecuteTar;
    if (message)
    {
        *(uint32_t*)((uint64_t)message + offset_exc_PJKBDOJLDNN) = CFFPIACECIG(targetID);
        *(int64_t*)((uint64_t)message + offset_exc_EGAMAMKBENE) = 1;
        GameFacade_Send(951, message, 2, 0);
    }
}

void AutoExecute() {
    void *LocalPlayer = Current_Local_Player();

    if(MasterBool.autoexecute){
        void *targetTeammate = GetKnockedEnemyNearby();
        if (LocalPlayer != nullptr && targetTeammate != nullptr) {
            COW_GamePlay_IHAAMHPPLMG_o tID = GetplayerID(targetTeammate);
            RequestExecuteTargetV2(LocalPlayer, tID);
        }
    }
}



#define offset_EMAOKNCFCKE (uintptr_t) Il2CppGetMethodOffset(OBFUSCATE("Assembly-CSharp.dll"), OBFUSCATE("COW.GamePlay"), OBFUSCATE("GPBDEDFKJNA"), OBFUSCATE("EMAOKNCFCKE"), 0)
void (*RefreshAllParams)(void *player) = (void (*)(void *))offset_EMAOKNCFCKE;

bool DownEnemySnap(void *enemy)
{
    if (!enemy) return false;

    void *enemyTransform = Component_get_transform(enemy);
    if (!enemyTransform) return false;

    Vector3 enemyRoot = Transform_INTERNAL_GetPosition(enemyTransform);

    void *HeadTF = TransformNode(*(void **)((uint64_t)enemy + _HeadTF));
    if (!HeadTF) return false;

    Vector3 enemyHead = Transform_INTERNAL_GetPosition(HeadTF);

    Vector3 headOffset;
    headOffset.X = enemyHead.X - enemyRoot.X;
    headOffset.Y = enemyHead.Y - enemyRoot.Y;
    headOffset.Z = enemyHead.Z - enemyRoot.Z;

    void *LocalPlayer = Current_Local_Player();
    if (!LocalPlayer) return false;

    void *LPHeadTF = TransformNode(*(void **)((uint64_t)LocalPlayer + _HeadTF));
    if (!LPHeadTF) return false;

    Vector3 localHead = Transform_INTERNAL_GetPosition(LPHeadTF);

    float offsets[] = { -1.4f, -1.6f, -1.8f, -2.0f, -3.0f, -3.75f };
    for (int i = 0; i < 4; i++)
    {
        Vector3 newRoot = enemyRoot;
        newRoot.Y += offsets[i];

        Vector3 expectedHead;
        expectedHead.X = newRoot.X + headOffset.X;
        expectedHead.Y = newRoot.Y + headOffset.Y;
        expectedHead.Z = newRoot.Z + headOffset.Z;

        void *hitObj = NULL;

        if (!Physics_Raycast(localHead, expectedHead, 12, &hitObj))
        {
            Transform_set_position(enemyTransform, newRoot);
            return true;
        }
    }
    return false;
}




void AllInOneDownKill(void *ClosestEnemy) {
    if (MasterBool.downplayer && ClosestEnemy != nullptr) {
        void *LocalPlayer = Current_Local_Player();
        Vector3 gotten = Transform_INTERNAL_GetPosition(Component_get_transform(LocalPlayer));
        Vector3 enemyPos = Transform_INTERNAL_GetPosition(Component_get_transform(ClosestEnemy));
        float realDistance = sqrt(pow(enemyPos.X - gotten.X, 2) +pow(enemyPos.Y - gotten.Y, 2) +pow(enemyPos.Z - gotten.Z, 2));
        if (realDistance < 150.0f) {
            enemyPos.Y -= 1.9f;
            Transform_set_position(Component_get_transform(ClosestEnemy), enemyPos);
        }
    }
}


void DownKillV2(void *clos) {
    static auto lastTick = std::chrono::steady_clock::now();
    auto now = std::chrono::steady_clock::now();
    long long elapsed = std::chrono::duration_cast<std::chrono::milliseconds>(now - lastTick).count();
    if (elapsed < 50) return;
    lastTick = now;

    void *localPlayer = Current_Local_Player();
    if (localPlayer == nullptr) return;
    std::vector<void *> enemies;
    bool enemiesFetched = false;
    if (MasterBool.downplayer) {
        if (clos != nullptr) {
            enemies.push_back(clos);
            enemiesFetched = true;
        }

        for (void *e: enemies) {
            if (!e) continue;
            void *eTf = Component_get_transform(e);
            if (!eTf) continue;
            Vector3 cur = Transform_INTERNAL_GetPosition(eTf);
            Vector3 target;
            target.X = cur.X;
            target.Z = cur.Z;
            target.Y = cur.Y - 2.8f;
            Transform_set_position(eTf, target);
        }
    }

    static bool isFlyLocked = false;
    static Vector3 flyLockPosition = Vector3::Zero();

    if (MasterBool.flyhack) {
        if (!enemiesFetched) {
            enemies.push_back(clos);
            enemiesFetched = true;
        }
        bool foundEnemy = !enemies.empty();

        if (foundEnemy) {
            void *tfLocal = Component_get_transform(localPlayer);
            if (!tfLocal) {
                isFlyLocked = false;
                return;
            }

            Vector3 localPos = Transform_INTERNAL_GetPosition(tfLocal);
            if (!isFlyLocked) {
                flyLockPosition = localPos;
                flyLockPosition.Y -= 2.5f;
                isFlyLocked = true;
            }

            localPos.Y = flyLockPosition.Y;
            Transform_set_position(tfLocal, localPos);
        } else {
            isFlyLocked = false;
        }
    } else {
        isFlyLocked = false;
    }
}

float TimerTakeDamageinit = 0.0f;
float TimerTakeDamageEnd  = 0.0004f;

void StartAimKillV2(void* enemy)
{
    if (MasterBool.Aimkilltpv2 || !(MasterBool.Aimkill || MasterBool.Aimkill360) || !enemy)
        return;

    void* local = Current_Local_Player();
    if (!local || local == enemy) return;

    if (IsDieing(local) || IsDieing(enemy)) return;

    // --- HitObjectInfo ---
    void* hitInfo = *(void**)((uintptr_t)local + _HitObjectInfoWp);
    if (!hitInfo) return;

    // --- Collider ---
    void* headCollider = get_HeadCollider(enemy);
    if (!headCollider) return;

    void* headGO = get_gameObject(headCollider);
    if (!headGO) return;

    // --- Positions ---
    Vector3 localHead = GetHeadPosition(local);
    Vector3 enemyHead = GetHeadPosition(enemy);

    // --- Direction ---
    float dx = enemyHead.X - localHead.X;
    float dy = enemyHead.Y - localHead.Y;
    float dz = enemyHead.Z - localHead.Z;

    float len = sqrtf(dx*dx + dy*dy + dz*dz);

    Vector3 dir = {0,0,0};
    if (len > 0.0001f)
    {
        float inv = 1.0f / len;
        dir.X = dx * inv;
        dir.Y = dy * inv;
        dir.Z = dz * inv;
    }

    // ✅ --- FULL HitInfo Setup ---
    *(void**)((uintptr_t)hitInfo + Hit_GameObject)   = headGO;
    *(void**)((uintptr_t)hitInfo + Hit_HeadCollider) = headCollider;

    *(Vector3*)((uintptr_t)hitInfo + Hit_HitLoc)     = enemyHead;
    *(Vector3*)((uintptr_t)hitInfo + Hit_Normal)     = dir;   // FIX
    *(Vector3*)((uintptr_t)hitInfo + Hit_RayDir)     = dir;

    *(Vector3*)((uintptr_t)hitInfo + Hit_StartPos)   = localHead;
    *(Vector3*)((uintptr_t)hitInfo + Hit_OrgStrtPos) = localHead;

    *(int*)((uintptr_t)hitInfo + Hit_Part)           = 1;
    *(bool*)((uintptr_t)hitInfo + Hit_Ignore)        = false;

    // --- Weapon ---
    void* weapon = GetWeaponOnHand(local);
    if (!weapon) return;

    static bool hasStartedDamage = false;
    if (!hasStartedDamage)
    {
        SetStartDamage(weapon, hitInfo);
        hasStartedDamage = true;
    }

    int baseDamage = GetDamage(weapon);
    int weaponID   = GetWeaponID(weapon);

    // --- DamageInfo ---
    static DamageInfo2_o* dmgInfo = nullptr;
    if (!dmgInfo)
        dmgInfo = (DamageInfo2_o*)Il2CppCreateClassInstance(
                OBFUSCATE("Assembly-CSharp.dll"),
                OBFUSCATE("COW.GamePlay"),
                OBFUSCATE("ELMGJKHIIAA")
        );

    if (!dmgInfo) return;
    memset(dmgInfo, 0, sizeof(DamageInfo2_o));

    auto playerID = GetplayerID(local);

    dmgInfo->Damager = playerID;
    dmgInfo->HitColliderType = 1;
    dmgInfo->BaseDamage = baseDamage;
    dmgInfo->Weapon = weapon;
    dmgInfo->FirePos = localHead;
    dmgInfo->HitPos  = enemyHead;
    dmgInfo->WeaponDataID = GetWeaponDataId(weapon);

    LCLHHHKFCFP(weapon, GKHECDLGAJA(local, hitInfo), headCollider, false, (DamageInfo2_o*)NULL);

    void* rawParams = *(void**)((uintptr_t)weapon + 0x590);
    if (!rawParams) return;
    // --- Params ---
    monoList<float*>* params = (monoList<float*>*)rawParams;
    if (!params) return;

    // --- Fire Sync ---
    StartFiring(local, weapon);
    StartWholeFiring(local, weapon);

    float now = get_time();
    if (now >= TimerTakeDamageinit)
    {
        TimerTakeDamageinit = now + TimerTakeDamageEnd;

        Player_TakeDamage(
                enemy,
                baseDamage,
                playerID,
                dmgInfo,
                weaponID,
                localHead,
                enemyHead,
                params,
                params,
                0
        );

        StopFire(local, weapon);
    }

    Syns_SwapWeapon_Impl(local, weapon);
}
//float TimerTakeDamageinit = 0.0f;
//float TimerTakeDamageEnd = 0.0004f;
//void StartAimKillV2(void* ClosestEnemy)
//{
//    if (MasterBool.Aimkilltpv2 || !(MasterBool.Aimkill || MasterBool.Aimkill360) || !ClosestEnemy) return;
//
//    //ApplyHook();
//
//    void* LocalPlayer = Current_Local_Player();
//    if (!LocalPlayer || LocalPlayer == ClosestEnemy) return;
//
//    if (IsDieing(LocalPlayer)) return;
//
//    void* enemyHeadCollider = get_HeadCollider(ClosestEnemy);
//    if (!enemyHeadCollider) return;
//
//    void* HitObjectInfo = *(void**)((uintptr_t)LocalPlayer + _HitObjectInfoWp);
//    if (!HitObjectInfo) return;
//
//    void* WeaponOnHand = GetWeaponOnHand(LocalPlayer);
//    if (!WeaponOnHand) return;
//
//    static bool hasStartedDamage = false;
//    if (!hasStartedDamage)
//    {
//        SetStartDamage(WeaponOnHand, HitObjectInfo);
//        hasStartedDamage = true;
//    }
//
//    int baseDamage = GetDamage(WeaponOnHand);
//    int weaponID = GetWeaponID(WeaponOnHand);
//
//    auto DamageInfo = (DamageInfo2_o*)offset_DamageInfo;
//    if (!DamageInfo) return;
//
//    COW_GamePlay_IHAAMHPPLMG_o playerID = GetplayerID(LocalPlayer);
//
//    Vector3 firePos = GetHeadPosition(LocalPlayer);
//    Vector3 hitPos = GetHeadPosition(ClosestEnemy);
//
//    void* headGameObject = get_gameObject(enemyHeadCollider);
//    if (!headGameObject) return;
//
//    DamageInfo->Damager = playerID;
//    DamageInfo->HitColliderType = 1;
//    DamageInfo->BaseDamage = baseDamage;
//    DamageInfo->Weapon = WeaponOnHand;
//    DamageInfo->FirePos = firePos;
//    DamageInfo->HitPos = hitPos;
//    DamageInfo->WeaponDataID = GetWeaponDataId(WeaponOnHand);
//
//    *(int*)((uintptr_t)HitObjectInfo + Hit_Part) = 1;
//    *(void**)((uintptr_t)HitObjectInfo + Hit_GameObject) = headGameObject;
//    *(void**)((uintptr_t)HitObjectInfo + Hit_HeadCollider) = enemyHeadCollider;
//
//    void* GetAiming = GKHECDLGAJA(LocalPlayer, HitObjectInfo);
//    if (!GetAiming) return;
//
//    auto WeaponDynamicInfo = (WeaponDynamicInfo2_o*)offset_WeaponDynamicInfo;
//    if (!WeaponDynamicInfo) return;
//
//    void* WeaponData = *(void**)((uintptr_t)WeaponOnHand + 0x64);
//    int Damage = *(int*)((uintptr_t)WeaponData + 0xD8);
//    int DamageIncrease = *(int*)((uintptr_t)WeaponData + 0xD8 + 0x4);
//    float rate = *(float*)((uintptr_t)WeaponData + 0xD8 + 0xC);
//
//    WeaponDynamicInfo->BiteArmor =              *(float*)((uintptr_t)WeaponData + 0xD8 + 0x3C); //done
//    WeaponDynamicInfo->ContinuousFireDamage = Damage + (rate * DamageIncrease);
//    WeaponDynamicInfo->DynamicChangeDamage =    rate;
//    WeaponDynamicInfo->DynamicDamageRatioHead = *(float*)((uintptr_t)WeaponData + 0xD8 + 0xAC);  //done
//    WeaponDynamicInfo->DynamicDamageRatioBody = *(float*)((uintptr_t)WeaponData + 0xD8 + 0xB0);  //done
//    WeaponDynamicInfo->DynamicDamageRatioLimb = *(float*)((uintptr_t)WeaponData + 0xD8 + 0xB4);  //done
//    WeaponDynamicInfo->BoostDamage =             *(float*)((uintptr_t)WeaponData + 0xD8 + 0xEC); //done
//    WeaponDynamicInfo->ShieldDamageRatioBody =   *(float*)((uintptr_t)WeaponData + 0xD8 + 0xBC); //done
//    WeaponDynamicInfo->ShieldDamageRatioHead  =  *(float*)((uintptr_t)WeaponData + 0xD8 + 0xC0); //done
//    WeaponDynamicInfo->ShieldDamageRatioLimb =   *(float*)((uintptr_t)WeaponData + 0xD8 + 0xC4); //done
//    WeaponDynamicInfo->ShieldDamageRatioWeapon = *(float*)((uintptr_t)WeaponData + 0xD8 + 0xB8); //done
//
//
//    monoList<float *> * CheckParametros = LCLHHHKFCFP(WeaponOnHand, GetAiming, enemyHeadCollider, false, (DamageInfo2_o*)NULL);
//    if (!CheckParametros) return;
//
//    StartFiring(LocalPlayer, WeaponOnHand);
//    StartWholeFiring(LocalPlayer, WeaponOnHand);
//    if (get_time() >= TimerTakeDamageinit)
//    {
//        TimerTakeDamageinit = get_time() + TimerTakeDamageEnd;
//        Player_TakeDamage(ClosestEnemy,baseDamage,playerID,DamageInfo,weaponID,firePos,hitPos,CheckParametros,WeaponDynamicInfo,0);
//        StopFire(LocalPlayer, WeaponOnHand);
//    }
//    Syns_SwapWeapon_Impl(LocalPlayer, WeaponOnHand);
//}



struct message_C2S_RUDP_TakeDamage_Req_o2 {
        void *klass;
        void *monitor;
        bool UDPClientMessageBase_m_GetFromPool;
        uint32_t ALFINFGBOBE;
        uint16_t ECDBFHHNPMI;
        uint16_t EKCONDDBKFO;
        uint32_t BJBPPEBIPFA;
        uint32_t LIIGLCNGOHG;
        int32_t PIAMIOFEBKF;
        uint32_t HCMIEJEBKAL;
        uint8_t ODCJPCEJHPK;
        uint32_t CEDJCPLOLNE;
        message_DEACEIFBHJK_o* CNEICNJFGLM;
        message_DEACEIFBHJK_o* PGDEDHFOMCN;
        monoList<float*> * AALHLOAJLEE;
        uint32_t HOBOHHJNDNH;
        float AILHIPMKJKJ;
        uint64_t LHGGPCFJNOO;
        int8_t ACAKHEABPEJ;
        bool MJIHLDJNHLF;
        bool MBGCAHPACOH;
        System_Collections_Generic_List_byte__o * FIKOAMIDEHL;
        float IOGIIEFAALP;
        bool HDEJLJKNLCI;
};



void StartAimKillSend(void* ClosestEnemy)
{
    if (!MasterBool.Aimkillsend || !ClosestEnemy || MasterBool.Aimkilltpv2) return;

    static std::chrono::steady_clock::time_point s_V2_lastCall = std::chrono::steady_clock::now();
    auto nowV2 = std::chrono::steady_clock::now();
    auto elapsedV2 = std::chrono::duration_cast<std::chrono::milliseconds>(nowV2 - s_V2_lastCall).count();

    long long callDelayMs = 5;
    if (elapsedV2 < callDelayMs) return;

    if (!_GameFacade) return;

    void* MatchGame = *(void**)((uintptr_t)_GameFacade + _StaticClass);
    if (!MatchGame) return;

    void* ClassMatchGame = *(void**)((uintptr_t)MatchGame + _MatchGame);
    if (!ClassMatchGame) return;

    void* current_match = *(void**)((uintptr_t)ClassMatchGame + _Match);
    if (!current_match) return ;

    uint32_t matchStatus = *(uint32_t*)((uint64_t)current_match + _MatchState);
    if (matchStatus != 1) return;

    void* localPlayer = Current_Local_Player();
    if (!localPlayer) return;

    if (IsDieing(localPlayer)) return;

    void* weapon = GetWeaponOnHand(localPlayer);
    if (!weapon) return;

    auto baseDamage = GetDamage(weapon);
    if (baseDamage <= 0) baseDamage = 99;

    auto playerID_Local = GetplayerID(localPlayer);
    auto playerID_Enemy = GetplayerID(ClosestEnemy);

    void* objectPool = *(void**)((uintptr_t)localPlayer + _HitObjectInfoWp);
    if (!objectPool) return;

    DamageInfo2_o* damageBaseInfo = (DamageInfo2_o *)offset_DamageInfo;

    static bool hasStartedDamage = false;
    if (!hasStartedDamage)
    {
        SetStartDamage(weapon, objectPool);
        ((void* (*)(void *))offset_DamageS2C)(localPlayer);
        hasStartedDamage = true;
    }

    Vector3 firePos = GetHeadPosition(localPlayer);
    Vector3 hitPos = GetHeadPosition(ClosestEnemy);

    *(int *) ((char *) damageBaseInfo + Dmg_BaseDamage) = baseDamage;
    *(int *) ((char *) damageBaseInfo + Dmg_ColliderType) = 1;
    *(void **) ((char *) damageBaseInfo + Dmg_WeaponOnHand) = weapon;
    *(COW_GamePlay_IHAAMHPPLMG_o * )((char *) damageBaseInfo + Dmg_PlayerID) = playerID_Local;
    *(int*)((char*)damageBaseInfo + Dmg_WeaponDataId) = GetWeaponID(weapon);

    void* headCollider = get_HeadCollider(ClosestEnemy);
    if (!headCollider) return;

    *(void**)((uintptr_t)objectPool + Hit_GameObject) = get_gameObject(headCollider);
    *(void**)((uintptr_t)objectPool + Hit_HeadCollider) = headCollider;
    //*(int*)((uintptr_t)objectPool + Hit_Part) = 1;

    void* sl3 = GKHECDLGAJA(localPlayer, objectPool);
    auto* paramCheck = LCLHHHKFCFP(weapon, sl3, headCollider, false, (DamageInfo2_o *)NULL);
    if (!paramCheck) return;

    auto* damagePacket = (message_C2S_RUDP_TakeDamage_Req_o2*)((void* (*)(void*))offset_DamageS2C)(localPlayer);
    if (!damagePacket) return;

    damagePacket->UDPClientMessageBase_m_GetFromPool = true;
    damagePacket->ALFINFGBOBE = CFFPIACECIG(playerID_Enemy);
    damagePacket->LIIGLCNGOHG = CFFPIACECIG(playerID_Local);
    damagePacket->BJBPPEBIPFA = baseDamage;
    damagePacket->ODCJPCEJHPK = 1;
    damagePacket->PIAMIOFEBKF = GetWeaponID(weapon);
    damagePacket->HCMIEJEBKAL = GetUniqueID(weapon);
    damagePacket->CNEICNJFGLM = LHGGPDLOPAH(firePos);
    damagePacket->PGDEDHFOMCN = LHGGPDLOPAH(hitPos);
    damagePacket->HOBOHHJNDNH = LHGGPDLOPAH(hitPos)->HKNBHABJAJE;
    damagePacket->AALHLOAJLEE = paramCheck;
    damagePacket->MJIHLDJNHLF = false;
    damagePacket->MBGCAHPACOH = true;
    damagePacket->ACAKHEABPEJ = 0;
    //damagePacket->FIKOAMIDEHL = CreateByteList();
    damagePacket->IOGIIEFAALP = get_realtimeSinceStartup();
    damagePacket->HDEJLJKNLCI = true;

    StartFiring(localPlayer, weapon);
    StartWholeFiring(localPlayer, weapon);
    GameFacade_Send(106, damagePacket, 2, 0);
    RefreshAllParams(weapon);
    s_V2_lastCall = std::chrono::steady_clock::now();
    StopFire(localPlayer, weapon);
    Syns_SwapWeapon_Impl(localPlayer,weapon);
}


void Telekillkk(void* targetVivo)
{
    if (MasterBool.telehack)
    {
        void *LocalPlayer = Current_Local_Player();
        if (LocalPlayer != NULL) {
            void *weaponOnHand = GetWeaponOnHand(LocalPlayer);
            if (weaponOnHand != nullptr)
            {
                void* targetEnemy = targetVivo;
                if (targetEnemy != nullptr)
                {
                    if (MasterBool.telehack && targetEnemy != nullptr && LocalPlayer != nullptr) {
                        void* enemyRoot = TransformNode(*(void**)((uintptr_t)targetEnemy + _RootTF));
                        if (!enemyRoot) return;
                        Vector3 EnemyPos = Transform_INTERNAL_GetPosition(enemyRoot);

                        void* playerRoot = TransformNode(*(void**)((uintptr_t)LocalPlayer + _RootTF));
                        if (!playerRoot) return;
                        Vector3 LocalPos = Transform_INTERNAL_GetPosition(playerRoot);

                        float distance = Vector3Distance(EnemyPos, LocalPos);
                        if (distance <= 20.0f) {
                            Transform_set_position(Component_get_transform(targetEnemy),LocalPos);
                        }
                    }
                }
            }
        }
    }
    return;
}

void ForceAutoSwitchReliable(void* LocalPlayer) {

    if (MasterBool.autoswitch && MasterBool.enableESP)
    {
        static int lastSlot = 2;
        void* weaponOnHand = GetWeaponOnHand(LocalPlayer);
        if (!weaponOnHand) return;
        int newSlot = (lastSlot == 1) ? 2 : 1;
        SwapWeapon(LocalPlayer, newSlot, 1);
        lastSlot = newSlot;
    }
}


bool fastSwitchPatched = false;
void FastSwitch() {
    if (Current_Local_Player() != nullptr && MasterBool.fastswitch) {
        float *fASTSWITCH = (float *)((uint64_t)Current_Local_Player() +  _FastSwitch);
        if(fASTSWITCH != nullptr){
            *fASTSWITCH = 0.0f;
        }
    }
}


Vector3 MarkedLoc()
{
    if (!_GameFacade) return Vector3::Zero();

    void* StaticGameFacade = *(void**)((uint64_t)_GameFacade + _StaticClass);
    if (!StaticGameFacade) return Vector3::Zero();

    void* CurrentGame = *(void**)((uint64_t)StaticGameFacade + _MatchGame);
    if (!CurrentGame) return Vector3::Zero();

    void* GameScene = *(void**)((uint64_t)CurrentGame + _UiScene);
    if (!GameScene) return Vector3::Zero();

    void* BigMapRoot = *(void**)((uint64_t)GameScene + _UiMapCtrl);
    if (!BigMapRoot) return Vector3::Zero();

    void* MapContent = *(void**)((uint64_t)BigMapRoot + _MapContectCtrl);
    if (!MapContent) return Vector3::Zero();

    void* LocalMapMark = *(void**)((uint64_t)MapContent + _LocalMarkCtrl);
    if (!LocalMapMark) return Vector3::Zero();

    Vector3 MarkPos = *(Vector3*)((uint64_t)LocalMapMark + _LocalMarkPos);
    return MarkPos;
}

#include <thread>
#include <chrono>


void SuperFastAutoSwitchLoop1() {
    static auto last = std::chrono::steady_clock::now();
    auto now = std::chrono::steady_clock::now();
    long long elapsed = std::chrono::duration_cast<std::chrono::milliseconds>(now - last).count();
    if (elapsed < 300) return;
    last = now;
    void *localPlayer = Current_Local_Player();
    if (localPlayer == nullptr) return;
    ForceAutoSwitchReliable(localPlayer);
}


bool (*old_IsWeaponInAutoCharge)(void *instance);
bool IsWeaponInAutoCharge_Hook(void *instance) {
    if (instance != nullptr && MasterBool.autofire && MasterBool.enableESP) {
        void *LocalPlayer = Current_Local_Player();
        if (LocalPlayer != nullptr) {
            void *ClosestEnemy = GetEnemyInsideScreen();
            if (ClosestEnemy != nullptr) {
                void *Weapon = GetWeaponOnHand(LocalPlayer);
                if (Weapon != nullptr) {
                    if (isEnemyInRangeWeapon(LocalPlayer, ClosestEnemy, Weapon)) {
                        if (isVisible_Aimbot(ClosestEnemy)) {
                            return true;
                        }
                    }
                }
            }
        }
    }
    return old_IsWeaponInAutoCharge(instance);
}

bool isInsideFOV(int x, int y) {

    float circle_x = g_screenWidth / 2;
    float circle_y = g_screenHeight / 2;
    float rad = 290.0f;
    return (x - circle_x) * (x - circle_x) + (y - circle_y) * (y - circle_y) <= rad * rad;
}
void* BestEnemyFind()
{
    static std::vector<std::pair<float, void*>> s_adiFovList;
    static size_t s_adiIndex = 0;
    s_adiFovList.clear();
    void* StaticGameFacade = *(void**)((uint64_t)_GameFacade + _StaticClass);
    if (!StaticGameFacade) return nullptr;
    void *ClassMatchGame = *(void **) ((uint64_t) StaticGameFacade + _MatchGame);
    if (ClassMatchGame == nullptr) return nullptr;
    void *current_match = *(void **) ((uint64_t) ClassMatchGame + _Match);
    if (current_match == nullptr) return nullptr;
    auto matchStatus = *(uint32_t *) ((uint64_t) current_match + _MatchState);
    if (matchStatus != 1) return nullptr;
    void *CurrentLocalPlayer = Current_Local_Player();
    if (CurrentLocalPlayer == nullptr) return nullptr;

    Vector3 v2Middle = Vector3((float)(g_screenWidth / 2), (float)(g_screenHeight / 2));

    auto players = GetEntities(current_match);
    for (auto player: players) {
        if (player == nullptr || player == CurrentLocalPlayer) continue;
        if (IsDieing(player)) continue;
        if (!IsStreamerVisible(player) || IsLocalTeammate(player) || GetHp(player) <= 0) continue;
        void *HeadTF = TransformNode(*(void **) ((uint64_t) player + _HeadTF));
        if (HeadTF == nullptr) continue;
        Vector3 currentLocation = Transform_INTERNAL_GetPosition(HeadTF);
        Vector3 WorldToScreenHead = WorldToScreenPoint(currentLocation);
        if (WorldToScreenHead.Z < 0.01f) continue;
        if (!isInsideFOV((int)WorldToScreenHead.X, (int)WorldToScreenHead.Y)) continue;
        Vector3 v2Loc = Vector3(WorldToScreenHead.X, WorldToScreenHead.Y);
        float dist = (float)Vector3Distance(v2Middle, v2Loc);
        s_adiFovList.push_back(std::make_pair(dist, player));
    }
    if (s_adiFovList.empty()) return nullptr;
    std::sort(s_adiFovList.begin(), s_adiFovList.end(), [](const std::pair<float, void*>& a, const std::pair<float, void*>& b) { return a.first < b.first; });
    size_t idx = s_adiIndex % s_adiFovList.size();
    void* ret = s_adiFovList[idx].second;
    s_adiIndex++;
    return ret;
}

void* BestEnemyFind360()
{
    static std::vector<std::pair<float, void*>> enemyList;
    static size_t index = 0;
    enemyList.clear();
    void* StaticGameFacade = *(void**)((uint64_t)_GameFacade + _StaticClass);
    if (!StaticGameFacade) return nullptr;
    void *ClassMatchGame = *(void **)((uint64_t)StaticGameFacade + _MatchGame);
    if (!ClassMatchGame) return nullptr;
    void *current_match = *(void **)((uint64_t)ClassMatchGame + _Match);
    if (!current_match) return nullptr;
    auto matchStatus = *(uint32_t*)((uint64_t)current_match + _MatchState);
    if (matchStatus != 1) return nullptr;
    void *LocalPlayer = Current_Local_Player();
    if (!LocalPlayer) return nullptr;
    void *LocalTF = Component_get_transform(LocalPlayer);
    if (!LocalTF) return nullptr;
    Vector3 LocalPos = Transform_INTERNAL_GetPosition(LocalTF);

    auto players = GetEntities(current_match);
    for (auto player: players) {
        void* enemy = player;
        if (!enemy || enemy == LocalPlayer)continue;
        if (IsDieing(enemy))continue;
        if (IsLocalTeammate(enemy)) continue;
        if (GetHp(enemy) <= 0)continue;
        void *HeadTF = TransformNode(*(void**)((uint64_t)enemy + _HeadTF));
        if (!HeadTF) continue;
        Vector3 enemyPos = Transform_INTERNAL_GetPosition(HeadTF);
        float distance = Vector3Distance(LocalPos, enemyPos);
        enemyList.push_back(std::make_pair(distance, enemy));
    }
    if (enemyList.empty()) return nullptr;
    std::sort(enemyList.begin(), enemyList.end(),[](const std::pair<float, void*>& a, const std::pair<float, void*>& b){return a.first < b.first;});
    size_t idx = index % enemyList.size();
    void* result = enemyList[idx].second;
    index++;
    return result;
}
#include <math.h>

Quaternion Quaternion_Euler(float x, float y, float z)
{
    float radX = x * (M_PI / 180.0f);
    float radY = y * (M_PI / 180.0f);
    float radZ = z * (M_PI / 180.0f);

    float cx = cos(radX * 0.5f);
    float sx = sin(radX * 0.5f);
    float cy = cos(radY * 0.5f);
    float sy = sin(radY * 0.5f);
    float cz = cos(radZ * 0.5f);
    float sz = sin(radZ * 0.5f);

    Quaternion q;

    q.W = cx * cy * cz + sx * sy * sz;
    q.X = sx * cy * cz - cx * sy * sz;
    q.Y = cx * sy * cz + sx * cy * sz;
    q.Z = cx * cy * sz - sx * sy * cz;

    return q;
}


static bool supermanActive = false;
static Vector3 lastPos = Vector3(0,0,0);
void SupermanJump(void* player)
{
    if (!player) return;
    void* tf = Component_get_transform(player);
    if (!tf) return;
    bool jumpReq = GetPhysicalCCT(player);
    bool falling = IsPlayerFalling(player);
    Vector3 pos = Transform_INTERNAL_GetPosition(tf);
    Vector3 move = pos - lastPos;
    float yaw;
    float pitch = 25.0f;
    Vector3 currentEuler = Quaternion::ToEuler(Transform_get_rotation(tf));
    if (move.Z > 0.01f)
    {
        yaw = atan2(move.X, move.Z) * 57.29578f;
        Vector3 forward = Transform_get_forward(tf);
        float dot = forward.X * move.X + forward.Z * move.Z;
        if (dot < 0) pitch = -25.0f;
    }
    else
    {
        yaw = currentEuler.Y;
    }
    if (falling && (jumpReq || !supermanActive))
    {
        Quaternion rot = Quaternion_Euler(pitch, yaw, 0.0f);
        Transform_set_rotation(tf, rot);
        supermanActive = true;
    }
    if (!falling && supermanActive)
    {
        Quaternion rot = Quaternion_Euler(0.0f, yaw, 0.0f);
        Transform_set_rotation(tf, rot);
        supermanActive = false;
    }
    lastPos = pos;
}

void TeleDefender() {
    if (!MasterBool.teledifender)return;
    void *LocalPlayer = Current_Local_Player();
    if (!LocalPlayer) return;
    void *aimTarget = BestEnemyFind360();
    if (!aimTarget) return;
    Vector3 EnemyHeadPos = GetHeadPosition(aimTarget);
    Vector3 cam = CameraMain(LocalPlayer);
    float distance = Vector3::Distance(GetHeadPosition(LocalPlayer), EnemyHeadPos);
    Quaternion targetRotation = GetRotationToLocation(EnemyHeadPos, 0.0f, cam);
    if (!isEnemyInRangeWeapon(LocalPlayer, aimTarget, GetWeaponOnHand(LocalPlayer))) return;
    if (isVisible_Aimbot(aimTarget)) {
        set_aim(LocalPlayer, targetRotation);
    }
}


void AESPName()
{
    static monoString* globalName = nullptr;
    if (globalName == nullptr)
    {
        std::string gameName = (getPackageName() == "com.dts.freefiremax") ? "Free Fire Max" : "Free Fire";
        std::string cachedText = " KUXL X A4HX - " + gameName;
        globalName = (monoString*)Il2CppString::Create(cachedText.c_str());
    }
    if (globalName != nullptr)
    {
        ShowCenterUpTeammateTips(globalName, 0.2f);
    }
}



void ApplyFlyMap(void* localPlayer) {
    static bool mapTpSequenceActive = false;
    static int mapTpSequenceStep = 0;
    static std::chrono::steady_clock::time_point mapTpSequenceTime = std::chrono::steady_clock::now();

    if (!localPlayer) return;
    if (MasterBool.flyX80) return;
    if(MasterBool.flyhackop) {
        void *transform = Component_get_transform(localPlayer);
        if (!transform) return;
        Vector3 pos = Transform_INTERNAL_GetPosition(transform);
        pos.Y += 0.10f;
        Transform_set_position(transform, pos);

        if (MasterBool.mapateleport) {
            if (!mapTpSequenceActive) {
                mapTpSequenceActive = true;
                mapTpSequenceStep = 0;
                mapTpSequenceTime = std::chrono::steady_clock::now();
            }

            if (mapTpSequenceStep == 0) {
                // Step 1: first move up like Fly X80.
                Vector3 upPos = Transform_INTERNAL_GetPosition(transform);
                upPos.Y += 80.0f;
                Transform_set_position(transform, upPos);
                mapTpSequenceStep = 1;
                mapTpSequenceTime = std::chrono::steady_clock::now();
            } else if (mapTpSequenceStep == 1) {
                auto now = std::chrono::steady_clock::now();
                auto elapsed = std::chrono::duration_cast<std::chrono::milliseconds>(now - mapTpSequenceTime).count();
                if (elapsed >= 150) {
                    // Step 2: then teleport to marked location.
                    Vector3 marked = MarkedLoc();
                    marked.Y += 80.0f;
                    Transform_set_position(transform, marked);
                    MasterBool.mapateleport = false;
                    mapTpSequenceActive = false;
                    mapTpSequenceStep = 0;
                }
            }
        } else {
            mapTpSequenceActive = false;
            mapTpSequenceStep = 0;
        }

        if (MasterBool.autoteleport) {
            for (int i = 0; i < 3; i++) {
                Vector3 gotten = Transform_INTERNAL_GetPosition(
                        Component_get_transform(localPlayer));
                Vector3 enemyPos = Transform_INTERNAL_GetPosition(
                        Component_get_transform(BestEnemyFind360()));
                float realDistance = sqrt(
                        pow(enemyPos.X - gotten.X, 2) + pow(enemyPos.Y - gotten.Y, 2) +
                        pow(enemyPos.Z - gotten.Z, 2));
                if (realDistance < 200.0f) {
                    Vector3 coord;
                    coord.X = enemyPos.X;
                    coord.Y = enemyPos.Y;
                    coord.Z = enemyPos.Z + 1.5f;
                    Transform_set_position(Component_get_transform(localPlayer), coord);
                }
            }
            MasterBool.autoteleport = false;
        }
    }
}

void ApplyFlyX80(void* localPlayer) {
    static bool isFlyX80Locked = false;
    static Vector3 flyX80LockPosition = Vector3::Zero();
    if (!localPlayer) {
        isFlyX80Locked = false;
        return;
    }

    if (MasterBool.flyX80) {
        void *transform = Component_get_transform(localPlayer);
        if (!transform) {
            isFlyX80Locked = false;
            return;
        }

        Vector3 currentPos = Transform_INTERNAL_GetPosition(transform);
        if (!isFlyX80Locked) {
            flyX80LockPosition = currentPos;
            flyX80LockPosition.Y += 75.0f;
            isFlyX80Locked = true;
        }

        currentPos.X = flyX80LockPosition.X;
        currentPos.Y = flyX80LockPosition.Y;
        currentPos.Z = flyX80LockPosition.Z;
        Transform_set_position(transform, currentPos);
    } else {
        isFlyX80Locked = false;
    }
}

std::chrono::steady_clock::time_point last_update_time = std::chrono::steady_clock::now();
GCommon_AnimationRuntimeHandle_o *(*GetCurrentRunningHandler)(GCommon_AnimationSystemComponent_o *Instance,int32_t layerIndex);
GCommon_AnimationRuntimeHandle_o *_GetCurrentRunningHandler(GCommon_AnimationSystemComponent_o *Instance,int32_t layerIndex)
{
    if (Instance != nullptr && MasterBool.enableESP) {
            std::chrono::steady_clock::time_point current_time = std::chrono::steady_clock::now();
            auto elapsed_time = std::chrono::duration_cast<std::chrono::milliseconds>(current_time - last_update_time).count();
            if (elapsed_time > 35) {

                TeleDefender();
                AESPName();
                AutoRevive();
                FastSwitch();
                SuperFastAutoSwitchLoop1();
                AutoExecute();

                void *LocalPlayer = Current_Local_Player();
                if (LocalPlayer != nullptr) {

                    ApplyFlyMap(LocalPlayer);
                    ApplyFlyX80(LocalPlayer);
                    void* weaponOnHand = GetWeaponOnHand(LocalPlayer);
                    void *ClosestEnemyv2 = BestEnemyFind();
                    if (weaponOnHand != nullptr && (MasterBool.Aimkill || MasterBool.NoBulletTracking)) {
                        if (isEnemyInRangeWeapon(LocalPlayer, ClosestEnemyv2, weaponOnHand)) {
                            if (!MasterBool.downaimkill) {
                                SmartEnemyMovementTracker(ClosestEnemyv2);
                            }
                            if (isVisible_Aimbot(ClosestEnemyv2)) {
                                StartAimKillV2(ClosestEnemyv2);
                            }
                        }
                    }

                    void *ClosestEnemy360 = BestEnemyFind360();
                    if (weaponOnHand != nullptr && MasterBool.Aimkillsend && ClosestEnemy360 != nullptr) {
                        if (isEnemyInRangeWeapon(LocalPlayer, ClosestEnemy360, weaponOnHand)) {
                            if (!MasterBool.downaimkill) {
                                SmartEnemyMovementTracker(ClosestEnemy360);
                            }
                            if (isVisible_Aimbot(ClosestEnemy360)) {
                                StartAimKillSend(ClosestEnemy360);
                            }
                        }
                    }


                    if (weaponOnHand != nullptr && MasterBool.Aimkill360 && ClosestEnemy360 != nullptr) {
                        if (isEnemyInRangeWeapon(LocalPlayer, ClosestEnemy360, weaponOnHand)) {
                            if (!MasterBool.downaimkill) {
                                SilentGhostPull(ClosestEnemy360,nullptr);
                            }
                            if (isVisible_Aimbot(ClosestEnemy360)) {
                                StartAimKillV2(ClosestEnemy360);
                            }
                        }
                    }

                    void *ClosestEnemy = ClosestEnemyv2;
                    if (ClosestEnemy != nullptr) {

                        if (MasterBool.Aimkilltp && ClosestEnemy != nullptr) {
                            Vector3 gotten = Transform_INTERNAL_GetPosition(Component_get_transform(LocalPlayer));
                            Vector3 enemyPos = Transform_INTERNAL_GetPosition(Component_get_transform(ClosestEnemy));
                            float realDistance = sqrt(pow(enemyPos.X - gotten.X, 2) +pow(enemyPos.Y - gotten.Y, 2) +pow(enemyPos.Z - gotten.Z, 2));
                            if (realDistance < 9.0f) {
                                Vector3 coord = gotten;
                                Transform_set_position(Component_get_transform(ClosestEnemy), coord);
                            }
                        }

                        if (MasterBool.Aimkilltpv2) {
                            //ghoston();
                            Vector3 gotten = Transform_INTERNAL_GetPosition(Component_get_transform(LocalPlayer));
                            Vector3 enemyPos = Transform_INTERNAL_GetPosition(Component_get_transform(ClosestEnemy));

                            float realDistance = sqrt(pow(enemyPos.X - gotten.X, 2) +pow(enemyPos.Y - gotten.Y, 2) +pow(enemyPos.Z - gotten.Z, 2));
                            if (realDistance < 200.0f) {
                                Vector3 coord;
                                coord.X = enemyPos.X;// ✅ Add 0.5f to X
                                coord.Y = enemyPos.Y;        // ✅ Keep Y same
                                coord.Z = enemyPos.Z + 1.5f; // ✅ Add 0.5f to Z
                                Transform_set_position(Component_get_transform(LocalPlayer), coord);
                            }
                        }
                        if (MasterBool.teleportAnywhere) {
                            Vector3 enemyPos = Transform_INTERNAL_GetPosition(Component_get_transform(ClosestEnemy));
                            Vector3 coord;
                            coord.X = enemyPos.X;
                            coord.Y = enemyPos.Y;
                            coord.Z = enemyPos.Z + 1.5f;
                            Transform_set_position(Component_get_transform(LocalPlayer), coord);
                        }


                        if (MasterBool.Aimkillrotate && ClosestEnemy != nullptr) {
                            auto enemyTransform = Component_get_transform(ClosestEnemy);

                            static float spinAngle = 0.0f;
                            spinAngle += 15.0f;  // Rotation speed (higher = faster) 15.0f
                            if (spinAngle >= 360.0f) spinAngle = 0.0f;
                            Vector3 centerPos = Transform_INTERNAL_GetPosition(enemyTransform);
                            float radius = 5.0f;
                            Vector3 newPos;
                            newPos.X = centerPos.X + radius * cosf(spinAngle * 3.14159f / 180.0f);
                            newPos.Z = centerPos.Z + radius * sinf(spinAngle * 3.14159f / 180.0f);
                            newPos.Y = centerPos.Y + 0.01f;
                            Transform_set_position(enemyTransform, newPos);
                        }
                    }
                }

                last_update_time = std::chrono::steady_clock::now();
            }
            return GetCurrentRunningHandler(Instance, layerIndex);

    }
    return GetCurrentRunningHandler(Instance,layerIndex);
}



// NoBulletTracking
bool (*NoBUlletTractOriginal)(void* weapon, COW_GamePlay_MADMMIICBNN_o *hitInfo);
bool NoBUlletTract(void* weapon, COW_GamePlay_MADMMIICBNN_o *hitInfo) {
    if (MasterBool.enableESP && MasterBool.NoBulletTracking) {

        void *LocalPlayer = Current_Local_Player();
        if (LocalPlayer != nullptr) {
            void *weaponOnHand = GetWeaponOnHand(LocalPlayer);
            if (weaponOnHand != nullptr) {
                void *ClosestEnemys = GetEnemyInsideScreen();
                if (ClosestEnemys != nullptr) {
                    // Check if enemy is within weapon range
                    if (!isEnemyInRangeWeapon(LocalPlayer, ClosestEnemys, weaponOnHand)) {
                        return NoBUlletTractOriginal(weapon, hitInfo);
                    }
                    
                    if (MasterBool.smartmove) {
                        SmartEnemyMovementTracker(ClosestEnemys);
                    }
                    if(isVisible_Aimbot(ClosestEnemys)) {
                        void *HeadTF = TransformNode(*(void **) ((uint64_t) ClosestEnemys + _HeadTF));
                        Vector3 EnemayHead = Transform_INTERNAL_GetPosition(HeadTF);
                        void *HeadTF2 = TransformNode(*(void **) ((uint64_t) LocalPlayer + _HeadTF));
                        Vector3 LocalHead = Transform_INTERNAL_GetPosition(HeadTF2);

                        auto HeadCollider = get_HeadCollider(ClosestEnemys);
                        *(void **) ((uint64_t) hitInfo + Hit_GameObject) = get_gameObject(HeadCollider);//GetGameObject(HeadCollider);
                        *(void **) ((uint64_t) hitInfo + Hit_HeadCollider) = HeadCollider;
                        *(Vector3 *) ((uint64_t) hitInfo + Hit_HitLoc) = EnemayHead;
                        *(Vector3 *) ((uint64_t) hitInfo + Hit_Normal) = EnemayHead;
                        float v19 = EnemayHead.X - LocalHead.X;
                        float dy = EnemayHead.Y - LocalHead.Y;
                        float dz = EnemayHead.Z - LocalHead.Z;
                        float v21 = sqrtf(v19 * v19 + dy * dy + dz * dz);
                        Vector3 direction = {0, 0, 0};
                        if (v21 > 0.001f) {
                            direction.X = v19 / v21;
                            direction.Y = dy / v21;
                            direction.Z = dz / v21;
                        }
                        *(Vector3 *) ((uint64_t) hitInfo + Hit_RayDir) = direction;
                        *(Vector3 *) ((uint64_t) hitInfo + Hit_StartPos) = LocalHead;
                        *(Vector3 *) ((uint64_t) hitInfo + Hit_OrgStrtPos) = LocalHead;
                        *(int *) ((uint64_t) hitInfo + Hit_Part) = 1;
                        *(bool *) ((uint64_t) hitInfo + Hit_Ignore) = false;
                    }
                }
            }
        }
    }
    return NoBUlletTractOriginal(weapon, hitInfo);
}

bool(*MedikitRun)(bool* instance);
bool _MedikitRun(bool* instance)  {
    return (MasterBool.medikitrun && MasterBool.enableESP) ? false : MedikitRun(instance);
}
bool(*DoubleGun)(bool* instance);
bool _DoubleGun(bool* instance){
    return (MasterBool.doublegun && MasterBool.enableESP) ? true : DoubleGun(instance);
}
bool(*SpeedBypass)(bool* instance);
bool _SpeedBypass(bool* instance){
    return (MasterBool.speedhackjoy && MasterBool.enableESP) ? true : SpeedBypass(instance);
}
bool(*SpeedHack)(bool* instance);
bool _SpeedHack(bool* instance) {
    return (MasterBool.speedhackjoy && MasterBool.enableESP) ? true : SpeedHack(instance);
}
bool (*ResetGuest)(bool* instance);
bool _ResetGuest(bool* instance) {
    return (MasterBool.resetguest && MasterBool.enableESP) ? true : ResetGuest(instance);
}

typedef int (*CalcRealDamage_fn)(float, void*, void*, void*, void*, int, void*, void*, float, uint32_t);
static CalcRealDamage_fn orig_CalcRealDamage = nullptr;
static int hook_CalcRealDamage(float baseDamage, void* hitPart, void* damageInfo, void* damager, void* beDamager, int weaponDataID, void* damagerWeaponDynamicInfo, void* weapon, float overrideHeadshot, uint32_t flag) {
    int result = orig_CalcRealDamage(baseDamage, hitPart, damageInfo, damager, beDamager, weaponDataID, damagerWeaponDynamicInfo, weapon, overrideHeadshot, flag);
    if (MasterBool.enableESP && (MasterBool.Aimkill || MasterBool.Aimkill360) && result > 0) {
        int enemyHp = GetHp(beDamager);
        int weaponDamage = (int)baseDamage;
        if (enemyHp > 0 && enemyHp >= 30 && enemyHp <= 100 && weaponDamage > 0 && weaponDamage < 200 && weaponDamage >= enemyHp) {
            int killDamage = ((enemyHp + 9) / 10) * 10;
            if (killDamage < 10)  killDamage = 10;
            if (killDamage > 200) killDamage = 244;
            result = killDamage;
        } else {
            if (result > 200) {
                result = 244;
            }
            else{
                result = 244;
            }
        }
    }
    return result;
}

float (*old_GetCurrentDashSpeed)(void *instance);
float hook_GetCurrentDashSpeed(void *instance) {
    void* localPlayer = Current_Local_Player();
    if (instance != nullptr && instance == localPlayer && MasterBool.enableESP) {
        if (MasterBool.speedrun) {
            return 9.0f;
        }
    }
    return old_GetCurrentDashSpeed(instance);
}

static bool (*O_get_isGrounded)(void* instance);
bool Hook_get_isGrounded(void* instance) {
    if (MasterBool.flyhackop) {
        return true;
    }
    return O_get_isGrounded(instance);
}

void DumpDamagePacket(message_C2S_RUDP_TakeDamage_Req_o2* p) {
    if (!p) return;

    LOGI("==== Damage Packet Dump Start ====");

    LOGI("ALFINFGBOBE: %u", p->ALFINFGBOBE);
    LOGI("ECDBFHHNPMI: %u", p->ECDBFHHNPMI);
    LOGI("EKCONDDBKFO: %u", p->EKCONDDBKFO);
    LOGI("BJBPPEBIPFA: %u", p->BJBPPEBIPFA);
    LOGI("LIIGLCNGOHG: %u", p->LIIGLCNGOHG);
    LOGI("PIAMIOFEBKF: %d", p->PIAMIOFEBKF);
    LOGI("HCMIEJEBKAL: %u", p->HCMIEJEBKAL);
    LOGI("ODCJPCEJHPK: %u", p->ODCJPCEJHPK);
    LOGI("CEDJCPLOLNE: %u", p->CEDJCPLOLNE);

    LOGI("HOBOHHJNDNH: %u", p->HOBOHHJNDNH);
    LOGI("AILHIPMKJKJ: %f", p->AILHIPMKJKJ);
    LOGI("LHGGPCFJNOO: %llu", p->LHGGPCFJNOO);
    LOGI("ACAKHEABPEJ: %d", p->ACAKHEABPEJ);

    LOGI("MJIHLDJNHLF: %d", p->MJIHLDJNHLF);
    LOGI("MBGCAHPACOH: %d", p->MBGCAHPACOH);
    LOGI("IOGIIEFAALP: %f", p->IOGIIEFAALP);
    LOGI("HDEJLJKNLCI: %d", p->HDEJLJKNLCI);

    LOGI("CNEICNJFGLM: %p", p->CNEICNJFGLM);
    LOGI("PGDEDHFOMCN: %p", p->PGDEDHFOMCN);
    LOGI("AALHLOAJLEE (List<float*>): %p", p->AALHLOAJLEE);
    LOGI("FIKOAMIDEHL (List<byte>): %p", p->FIKOAMIDEHL);

    LOGI("==== Damage Packet Dump End ====");
}
struct message_C2S_RUDP_Manual_Zone_EnterOrExit_Req_Fields {
    void *klass;
    void *monitor;
    bool UDPClientMessageBase_m_GetFromPool;
    uint64_t UserID;
    uint32_t PlayerID;
    uint32_t ZoneID;
    bool EnterOrExit;
};
void DumpManual_Zone_EnterOrExitPacket(message_C2S_RUDP_Manual_Zone_EnterOrExit_Req_Fields* p) {
    if (!p) return;

    LOGI("==== Manual_Zone_EnterOrExit Packet Dump Start ====");
    LOGI("UserID: %llu", (unsigned long long)p->UserID);
    LOGI("PlayerID: %u", p->PlayerID);
    LOGI("ZoneID: %u", p->ZoneID);
    LOGI("EnterOrExit: %s", p->EnterOrExit ? "ENTER" : "EXIT");
    LOGI("==== Manual_Zone_EnterOrExit Packet Dump End ====");
}

bool (*old_GameFacade_Send)(uint32_t messageID, void *msg, uint8_t sendOption, bool cacheMsgAnyWay) = nullptr;
bool hook_GameFacade_Send(uint32_t messageID, void *msg, uint8_t sendOption, bool cacheMsgAnyWay) {
    LOGI("GameFacade_Send: ID = %u", messageID);
    if (messageID == 106 && msg != nullptr) {
        auto* damagePacket = (message_C2S_RUDP_TakeDamage_Req_o2 *)msg;
        DumpDamagePacket(damagePacket);
    }
    if (messageID == 322 && msg != nullptr) {
        auto* Manual_Zone_EnterOrExit = (message_C2S_RUDP_Manual_Zone_EnterOrExit_Req_Fields *)msg;
        DumpManual_Zone_EnterOrExitPacket(Manual_Zone_EnterOrExit);
    }
    return old_GameFacade_Send(messageID, msg, sendOption, cacheMsgAnyWay);
}


void *pthreadcreate(void *arg) {
    while (true) {
        if (getLibBase(targetLibName) != 0) {
            Il2CppAttach();
            //DobbyHook((void*)getRealOffset(0x4315F54), (void*)New_FFAnti, (void**)&Old_FFAnti);
            DobbyHook((void*) Il2CppGetMethodOffset(OBFUSCATE("UnityEngine.PhysicsModule.dll"),OBFUSCATE("UnityEngine"),OBFUSCATE("CharacterController"),OBFUSCATE("get_isGrounded"),0),(void*)Hook_get_isGrounded,(void**)&O_get_isGrounded);
            DobbyHook((void *) Il2CppGetMethodOffset(OBFUSCATE("Assembly-CSharp.dll"), OBFUSCATE("COW.GamePlay"), OBFUSCATE("Player"), OBFUSCATE("GetCurrentDashSpeed"), 0),(void *)hook_GetCurrentDashSpeed,(void **)&old_GetCurrentDashSpeed);
            //DobbyHook((void *) Il2CppGetMethodOffset(OBFUSCATE("Assembly-CSharp.dll"), OBFUSCATE("COW.GamePlay"), OBFUSCATE("ELMGJKHIIAA"), OBFUSCATE("EIHCOMDNIGJ"), 10), (void *)hook_CalcRealDamage, (void **)&orig_CalcRealDamage);
            DobbyHook((void *) Il2CppGetMethodOffset(OBFUSCATE("Assembly-CSharp.dll"),OBFUSCATE("COW.GamePlay"), OBFUSCATE("Player"),OBFUSCATE("IsWeaponInAutoCharge"), 0),(void *) IsWeaponInAutoCharge_Hook, (void **) &old_IsWeaponInAutoCharge);
            DobbyHook((void *) offset_SetStartDamage, (void *) NoBUlletTract,(void **) &NoBUlletTractOriginal);
            DobbyHook((void *) Il2CppGetMethodOffset(OBFUSCATE("Assembly-CSharp.dll"),OBFUSCATE("COW"), OBFUSCATE("GameConfig"),OBFUSCATE("get_ResetGuest"), 0),(void *) _ResetGuest, (void **) &ResetGuest);
            DobbyHook((void *) Il2CppGetMethodOffset(OBFUSCATE("Assembly-CSharp.dll"),OBFUSCATE("GCommon"),OBFUSCATE("AnimationSystemComponent"),OBFUSCATE("GetCurrentRunningHandler"), 1),(void *) _GetCurrentRunningHandler, (void **) &GetCurrentRunningHandler);
            DobbyHook((void *) Il2CppGetMethodOffset(OBFUSCATE("Assembly-CSharp.dll"),OBFUSCATE("COW.GamePlay"), OBFUSCATE("Player"),OBFUSCATE("IsMoving"), 0),(void *) _MedikitRun, (void **) &MedikitRun);
            DobbyHook((void *) Il2CppGetMethodOffset(OBFUSCATE("Assembly-CSharp.dll"),OBFUSCATE("message"), OBFUSCATE("LLOABGDLMGK"),OBFUSCATE("LEBIPIGPEEP"), 1),(void *) _SpeedBypass, (void **) &SpeedBypass);
            DobbyHook((void *) Il2CppGetMethodOffset(OBFUSCATE("Assembly-CSharp.dll"),OBFUSCATE("COW.GamePlay"), OBFUSCATE("Player"),OBFUSCATE("IsFoldWingGliding"), 0),(void *) _SpeedHack, (void **) &SpeedHack);
            //DobbyHook((void *) offset_GameFacade_Send, (void *) hook_GameFacade_Send, (void **) &old_GameFacade_Send);
            pthread_exit(0);
        }
        return NULL;
    }
}


__attribute__((constructor))
void initializer() {

    pthread_t ptid12;
    pthread_create(&ptid12, nullptr, pthreadcreate, nullptr);

    pthread_t ptid1;
    pthread_create(&ptid1, nullptr, CreateServer, nullptr);
}