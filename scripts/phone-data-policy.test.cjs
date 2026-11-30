const test=require('node:test'),assert=require('node:assert/strict');
const {assertPreservingAdb:check}=require('./phone-data-policy.cjs');
test('historical reset/uninstall/private-replacement commands are blocked without invoking ADB',()=>{
  for(const args of [
    ['shell','pm','clear','com.petegym.companion'],
    ['shell','pm clear --user 0 com.petegym.companion'],
    ['uninstall','com.petegym.companion'],
    ['shell','pm','uninstall','--user','0','com.petegym.companion'],
    ['shell','cmd','package','clear-data','com.petegym.companion'],
    ['shell','run-as','com.petegym.companion','rm','-r','files/training-media'],
    ['exec-out','run-as','com.petegym.companion','sh','-c','replacement'],
    ['install','-r','-d','older.apk']
  ])assert.throws(()=>check(args),/production training data/);
});
test('read-only checks, in-place update and separate test-package cleanup remain available',()=>{
  for(const args of [
    ['shell','run-as','com.petegym.companion','sha256sum','files/training-live.json'],
    ['shell','run-as','com.petegym.companion','cat','files/training-live.json'],
    ['install','-r','updated.apk'],
    ['uninstall','com.petegym.companion.test'],
    ['shell','pm','clear','com.petegym.companion.test']
  ])assert.doesNotThrow(()=>check(args));
});
